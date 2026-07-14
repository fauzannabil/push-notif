<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\NotificationReceiver;
use App\Services\PushNotification\NotificationService;
use Illuminate\Http\Request;

class NotificationController extends Controller
{
    public function __construct(protected NotificationService $service) {}

    /**
     * Inbox: dipanggil saat Android sync (buka app / pull-to-refresh / setelah offline).
     * Ini yang membuat sistem tetap benar walau push tidak sampai (HP mati saat dikirim).
     */
    public function index(Request $request)
    {
        $receivers = NotificationReceiver::with('notification')
            ->where('user_id', $request->user()->id)
            ->latest('created_at')
            ->paginate(20);

        return response()->json($receivers);
    }

    public function show(Request $request, int $id)
    {
        $receiver = NotificationReceiver::with('notification')
            ->where('user_id', $request->user()->id)
            ->where('app_notification_id', $id)
            ->firstOrFail();

        return response()->json($receiver);
    }

    public function markRead(Request $request)
    {
        $request->validate(['notification_id' => 'required|integer']);

        $this->service->markAsRead($request->notification_id, $request->user()->id);

        return response()->json(['message' => 'Ditandai sudah dibaca']);
    }

    /**
     * Jumlah notifikasi belum dibaca -> untuk badge counter di Android.
     */
    public function unreadCount(Request $request)
    {
        $count = NotificationReceiver::where('user_id', $request->user()->id)
            ->whereIn('status', ['sent', 'received'])
            ->count();

        return response()->json(['unread_count' => $count]);
    }
}
