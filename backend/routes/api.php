<?php

// Tempelkan blok ini ke routes/api.php Anda yang sudah ada.
// Asumsi: Anda sudah pakai Laravel Sanctum untuk auth API (sesuaikan jika beda).

use App\Http\Controllers\Api\DeviceController;
use App\Http\Controllers\Api\NotificationController;
use Illuminate\Support\Facades\Route;

Route::middleware('auth:sanctum')->group(function () {
    Route::post('/device/register', [DeviceController::class, 'register']);
    Route::post('/device/unregister', [DeviceController::class, 'unregister']);

    Route::get('/notifications', [NotificationController::class, 'index']);
    Route::get('/notifications/unread-count', [NotificationController::class, 'unreadCount']);
    Route::get('/notifications/{id}', [NotificationController::class, 'show']);
    Route::post('/notifications/read', [NotificationController::class, 'markRead']);
});
