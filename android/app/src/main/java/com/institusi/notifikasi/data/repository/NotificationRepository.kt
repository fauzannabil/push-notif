package com.institusi.notifikasi.data.repository

import android.content.Context
import android.provider.Settings
import com.google.firebase.messaging.FirebaseMessaging
import com.institusi.notifikasi.api.RetrofitClient
import com.institusi.notifikasi.data.local.AppDatabase
import com.institusi.notifikasi.data.local.NotificationEntity
import com.institusi.notifikasi.model.DeviceRegisterRequest
import com.institusi.notifikasi.model.MarkReadRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class NotificationRepository(private val context: Context) {

    private val api = RetrofitClient.create(context)
    private val dao = AppDatabase.getInstance(context).notificationDao()

    fun observeInbox(): Flow<List<NotificationEntity>> = dao.observeAll()
    fun observeUnreadCount(): Flow<Int> = dao.observeUnreadCount()

    /**
     * Kirim FCM token ke server + simpan device_id unik HP ini.
     * Dipanggil: setelah login, dan setiap kali onNewToken() dipanggil Firebase.
     */
    suspend fun registerDevice(token: String? = null) {
        val fcmToken = token ?: FirebaseMessaging.getInstance().token.await()
        val deviceId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)

        api.registerDevice(
            DeviceRegisterRequest(device_id = deviceId, fcm_token = fcmToken)
        )
    }

    /**
     * Sinkron inbox dari server ke Room. Ini sumber kebenaran utama
     * (bukan payload push semata), sesuai prinsip "Firebase hanya pengantar".
     */
    suspend fun syncFromServer(page: Int = 1) {
        val response = api.getNotifications(page)
        if (!response.isSuccessful) return

        val entities = response.body()?.data?.map {
            NotificationEntity(
                id = it.notification.id,
                title = it.notification.title,
                body = it.notification.body,
                type = it.notification.type,
                referenceId = it.notification.reference_id,
                status = it.status,
                createdAt = it.notification.created_at,
                readAt = it.read_at,
            )
        } ?: emptyList()

        dao.insertAll(entities)
    }

    suspend fun markAsRead(notificationId: Int) {
        api.markAsRead(MarkReadRequest(notificationId))
        dao.markRead(notificationId, java.time.Instant.now().toString())
    }

    suspend fun logout() {
        api.unregisterDevice(mapOf("device_id" to Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)))
        dao.clear()
    }
}
