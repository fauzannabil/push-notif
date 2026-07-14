package com.institusi.notifikasi.firebase

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.institusi.notifikasi.R
import com.institusi.notifikasi.data.local.AppDatabase
import com.institusi.notifikasi.data.repository.NotificationRepository
import com.institusi.notifikasi.ui.detail.NotificationDetailActivity
import com.institusi.notifikasi.util.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Menerima push dari Firebase, lalu:
 * 1. Menampilkan notifikasi system tray (untuk saat app di background)
 * 2. Sinkron ke server untuk memastikan status "received" tercatat & data lokal (Room) up to date
 *
 * PENTING: payload dikirim sebagai "data message" (bukan "notification message") dari Laravel,
 * supaya kita bisa handle sendiri baik saat app foreground maupun background.
 */
class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Token bisa berubah kapan saja (reinstall, clear data, dsb) -> wajib dikirim ulang ke server
        val session = SessionManager(applicationContext)
        if (session.isLoggedIn()) {
            CoroutineScope(Dispatchers.IO).launch {
                val repo = NotificationRepository(applicationContext)
                repo.registerDevice(token)
            }
        } else {
            session.savePendingFcmToken(token) // kirim nanti setelah login
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val title = message.data["title"] ?: message.notification?.title ?: "Notifikasi"
        val body = message.data["body"] ?: message.notification?.body ?: ""
        val notificationId = message.data["notification_id"]?.toIntOrNull()
        val type = message.data["type"] ?: "general"

        showSystemNotification(title, body, notificationId)

        // Simpan ke Room + sync status "received" ke server, supaya inbox lokal langsung update
        CoroutineScope(Dispatchers.IO).launch {
            val repo = NotificationRepository(applicationContext)
            repo.syncFromServer() // ambil ulang dari server -> selalu konsisten (sesuai prinsip "Firebase hanya pengantar")
        }
    }

    private fun showSystemNotification(title: String, body: String, notificationId: Int?) {
        val channelId = "default_channel"
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Notifikasi Umum", NotificationManager.IMPORTANCE_HIGH)
            manager.createNotificationChannel(channel)
        }

        val intent = Intent(this, NotificationDetailActivity::class.java).apply {
            putExtra("notification_id", notificationId ?: -1)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this, notificationId ?: 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        manager.notify(notificationId ?: System.currentTimeMillis().toInt(), notification)
    }
}
