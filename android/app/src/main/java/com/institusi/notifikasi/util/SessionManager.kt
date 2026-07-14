package com.institusi.notifikasi.util

import android.content.Context

/**
 * Penyimpanan sesi sederhana. Untuk kebutuhan lebih aman di produksi,
 * pertimbangkan EncryptedSharedPreferences (androidx.security:security-crypto).
 */
class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)

    fun saveToken(token: String) = prefs.edit().putString("token", token).apply()
    fun getToken(): String? = prefs.getString("token", null)
    fun isLoggedIn(): Boolean = getToken() != null

    fun saveUserName(name: String) = prefs.edit().putString("user_name", name).apply()
    fun getUserName(): String? = prefs.getString("user_name", null)

    // Menyimpan token FCM yang datang SEBELUM user login, supaya bisa dikirim setelah login
    fun savePendingFcmToken(token: String) = prefs.edit().putString("pending_fcm_token", token).apply()
    fun getPendingFcmToken(): String? = prefs.getString("pending_fcm_token", null)
    fun clearPendingFcmToken() = prefs.edit().remove("pending_fcm_token").apply()

    fun clear() = prefs.edit().clear().apply()
}
