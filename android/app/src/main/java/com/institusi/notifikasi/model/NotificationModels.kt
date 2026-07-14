package com.institusi.notifikasi.model

data class LoginRequest(val email: String, val password: String)
data class LoginResponse(val token: String, val user: UserDto)
data class UserDto(val id: Int, val nama: String, val email: String)

data class DeviceRegisterRequest(
    val device_id: String,
    val fcm_token: String,
    val app_version: String? = null,
)

data class NotificationDto(
    val id: Int,
    val title: String,
    val body: String,
    val type: String,
    val reference_id: String?,
    val payload: Map<String, String>?,
    val created_at: String,
)

data class NotificationReceiverDto(
    val app_notification_id: Int,
    val status: String,
    val read_at: String?,
    val notification: NotificationDto,
)

data class MarkReadRequest(val notification_id: Int)
data class UnreadCountResponse(val unread_count: Int)

data class PaginatedResponse<T>(
    val data: List<T>,
    val current_page: Int,
    val last_page: Int,
)
