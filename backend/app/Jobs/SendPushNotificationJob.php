<?php

namespace App\Jobs;

use App\Services\PushNotification\NotificationService;
use Illuminate\Bus\Queueable;
use Illuminate\Contracts\Queue\ShouldQueue;
use Illuminate\Foundation\Bus\Dispatchable;
use Illuminate\Queue\InteractsWithQueue;
use Illuminate\Queue\SerializesModels;

class SendPushNotificationJob implements ShouldQueue
{
    use Dispatchable, InteractsWithQueue, Queueable, SerializesModels;

    public int $tries = 3;
    public int $backoff = 30; // detik, naik tiap retry karena Laravel default backoff array bisa dipakai juga

    /**
     * @param  array<int>|null  $userIds  null = kirim ke semua (send to all)
     */
    public function __construct(
        protected string $title,
        protected string $body,
        protected string $type,
        protected ?string $referenceId = null,
        protected array $payload = [],
        protected ?array $userIds = null,
        protected ?string $idempotencyKey = null,
    ) {}

    public function handle(NotificationService $service): void
    {
        if ($this->userIds === null) {
            $service->sendToAll($this->title, $this->body, $this->type, $this->referenceId, $this->payload, $this->idempotencyKey);

            return;
        }

        $service->sendToUsers($this->title, $this->body, $this->type, $this->userIds, $this->referenceId, $this->payload, $this->idempotencyKey);
    }
}
