<?php

namespace App\Services\PushNotification;

use App\Models\AppNotification;
use App\Models\Device;
use App\Models\NotificationReceiver;
use App\Models\User;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Log;

class NotificationService
{
    public function __construct(protected PushDriverInterface $driver)
    {
        // $driver di-resolve dari service container (lihat AppServiceProvider),
        // jadi mengganti channel (Firebase -> Email/Telegram/WA) tidak menyentuh kode di bawah ini sama sekali.
    }

    /**
     * Kirim ke SEMUA user aktif.
     */
    public function sendToAll(string $title, string $body, string $type, ?string $referenceId = null, array $payload = [], ?string $idempotencyKey = null): AppNotification
    {
        $userIds = User::query()->where('status', 'active')->pluck('id');

        return $this->dispatch($title, $body, $type, $referenceId, $payload, $userIds->all(), $idempotencyKey);
    }

    /**
     * Kirim ke user tertentu (berdasarkan ID), mis: hasil query "Send To Selected" atau "Send To Role".
     */
    public function sendToUsers(string $title, string $body, string $type, array $userIds, ?string $referenceId = null, array $payload = [], ?string $idempotencyKey = null): AppNotification
    {
        return $this->dispatch($title, $body, $type, $referenceId, $payload, $userIds, $idempotencyKey);
    }

    protected function dispatch(
        string $title,
        string $body,
        string $type,
        ?string $referenceId,
        array $payload,
        array $userIds,
        ?string $idempotencyKey
    ): AppNotification {
        // Idempotency: kalau job pernah jalan sebagian lalu di-retry, jangan duplikasi record notifikasi.
        if ($idempotencyKey) {
            $existing = AppNotification::where('idempotency_key', $idempotencyKey)->first();
            if ($existing) {
                Log::info('Notifikasi dengan idempotency_key ini sudah pernah dibuat, skip duplikasi', [
                    'key' => $idempotencyKey,
                ]);

                return $existing;
            }
        }

        $notification = DB::transaction(function () use ($title, $body, $type, $referenceId, $payload, $userIds, $idempotencyKey) {
            $notification = AppNotification::create([
                'title' => $title,
                'body' => $body,
                'type' => $type,
                'reference_id' => $referenceId,
                'payload' => $payload,
                'idempotency_key' => $idempotencyKey,
            ]);

            $rows = array_map(fn ($userId) => [
                'app_notification_id' => $notification->id,
                'user_id' => $userId,
                'status' => 'pending',
                'created_at' => now(),
                'updated_at' => now(),
            ], array_unique($userIds));

            foreach (array_chunk($rows, 500) as $chunk) {
                NotificationReceiver::insert($chunk);
            }

            return $notification;
        });

        $this->pushToDevices($notification, $userIds);

        return $notification;
    }

    /**
     * Ambil semua FCM token milik user-user tsb lalu kirim via driver, chunk 500.
     */
    protected function pushToDevices(AppNotification $notification, array $userIds): void
    {
        $payload = array_merge($notification->payload ?? [], [
            'notification_id' => (string) $notification->id,
            'type' => $notification->type,
        ]);

        Device::query()
            ->whereIn('user_id', $userIds)
            ->where('is_active', true)
            ->select('id', 'user_id', 'fcm_token')
            ->chunkById(500, function ($devices) use ($notification, $payload) {
                $tokenToUserId = $devices->pluck('user_id', 'fcm_token');
                $tokens = $tokenToUserId->keys()->all();

                $result = $this->driver->sendToTokens($notification->title, $notification->body, $payload, $tokens);

                // Update status per receiver
                foreach ($result['success'] as $token) {
                    $userId = $tokenToUserId[$token] ?? null;
                    if ($userId) {
                        NotificationReceiver::where('app_notification_id', $notification->id)
                            ->where('user_id', $userId)
                            ->update(['status' => 'sent', 'sent_at' => now()]);
                    }
                }

                foreach ($result['failed'] as $token) {
                    $userId = $tokenToUserId[$token] ?? null;
                    if ($userId) {
                        NotificationReceiver::where('app_notification_id', $notification->id)
                            ->where('user_id', $userId)
                            ->update(['status' => 'failed', 'failure_reason' => 'fcm_temporary_error']);
                    }
                }

                // Token invalid (uninstall/expired) -> nonaktifkan device supaya tidak dicoba lagi
                if (! empty($result['invalid'])) {
                    Device::whereIn('fcm_token', $result['invalid'])->update(['is_active' => false]);
                }
            });
    }

    /**
     * Tandai notifikasi sudah dibaca oleh user (dipanggil dari endpoint mobile).
     */
    public function markAsRead(int $notificationId, int $userId): bool
    {
        return NotificationReceiver::where('app_notification_id', $notificationId)
            ->where('user_id', $userId)
            ->update(['status' => 'read', 'read_at' => now()]) > 0;
    }
}
