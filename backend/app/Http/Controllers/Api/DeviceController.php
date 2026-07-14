<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Device;
use Illuminate\Http\Request;

class DeviceController extends Controller
{
    /**
     * Dipanggil Android setiap kali app dibuka / token FCM refresh.
     * updateOrCreate berdasarkan device_id supaya tidak ada duplikat.
     */
    public function register(Request $request)
    {
        $validated = $request->validate([
            'device_id' => 'required|string|max:191',
            'fcm_token' => 'required|string|max:512',
            'app_version' => 'nullable|string|max:50',
        ]);

        $device = Device::updateOrCreate(
            ['device_id' => $validated['device_id']],
            [
                'user_id' => $request->user()->id,
                'fcm_token' => $validated['fcm_token'],
                'platform' => 'android',
                'app_version' => $validated['app_version'] ?? null,
                'last_login_at' => now(),
                'is_active' => true,
            ]
        );

        return response()->json(['message' => 'Device terdaftar', 'data' => $device]);
    }

    /**
     * Dipanggil saat logout supaya device tidak lagi menerima push.
     */
    public function unregister(Request $request)
    {
        $request->validate(['device_id' => 'required|string']);

        Device::where('device_id', $request->device_id)
            ->where('user_id', $request->user()->id)
            ->update(['is_active' => false]);

        return response()->json(['message' => 'Device dinonaktifkan']);
    }
}
