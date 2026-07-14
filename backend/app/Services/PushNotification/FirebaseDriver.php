<?php

namespace App\Services\PushNotification;

use Illuminate\Support\Facades\Log;
use Kreait\Firebase\Factory;
use Kreait\Firebase\Messaging\CloudMessage;
use Kreait\Firebase\Messaging\MulticastSendReport;
use Kreait\Firebase\Messaging\Notification as FirebaseNotification;

class FirebaseDriver implements PushDriverInterface
{
    protected $messaging;

    public function __construct()
    {
        $factory = (new Factory)->withServiceAccount(config('services.firebase.credentials'));
        $this->messaging = $factory->createMessaging();
    }

    public function sendToTokens(string $title, string $body, array $payload, array $tokens): array
    {
        $result = ['success' => [], 'invalid' => [], 'failed' => []];

        if (empty($tokens)) {
            return $result;
        }

        // FCM multicast max 500 token per request -> chunk supaya aman
        foreach (array_chunk($tokens, 500) as $chunk) {
            $message = CloudMessage::new()
                ->withNotification(FirebaseNotification::create($title, $body))
                ->withData(array_map('strval', $payload));

            /** @var MulticastSendReport $report */
            $report = $this->messaging->sendMulticast($message, $chunk);

            foreach ($report->getItems() as $item) {
                $token = $item->target()->value();

                if ($item->isSuccess()) {
                    $result['success'][] = $token;
                    continue;
                }

                if ($item->messageWasInvalid() || $item->isUnknownTokenError()) {
                    // token sudah tidak valid (uninstall / expired) -> perlu dihapus dari tabel devices
                    $result['invalid'][] = $token;
                    Log::info('FCM token invalid, akan dibersihkan', ['token' => $token]);
                    continue;
                }

                $result['failed'][] = $token;
                Log::warning('FCM gagal kirim sementara', [
                    'token' => $token,
                    'error' => (string) $item->error(),
                ]);
            }
        }

        return $result;
    }
}
