<?php

namespace App\Services\PushNotification;

interface PushDriverInterface
{
    /**
     * Kirim satu notifikasi ke banyak token sekaligus.
     *
     * @param  array<int, string>  $tokens
     * @return array{success: array<int, string>, invalid: array<int, string>, failed: array<int, string>}
     *         success = token yang berhasil, invalid = token perlu dihapus dari DB (device uninstall/unregistered),
     *         failed = gagal sementara (boleh di-retry, mis: timeout)
     */
    public function sendToTokens(string $title, string $body, array $payload, array $tokens): array;
}
