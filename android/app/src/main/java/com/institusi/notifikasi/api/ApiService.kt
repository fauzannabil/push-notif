package com.institusi.notifikasi.api

import com.institusi.notifikasi.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/device/register")
    suspend fun registerDevice(@Body request: DeviceRegisterRequest): Response<Unit>

    @POST("api/device/unregister")
    suspend fun unregisterDevice(@Body body: Map<String, String>): Response<Unit>

    @GET("api/notifications")
    suspend fun getNotifications(@Query("page") page: Int = 1): Response<PaginatedResponse<NotificationReceiverDto>>

    @GET("api/notifications/{id}")
    suspend fun getNotificationDetail(@Path("id") id: Int): Response<NotificationReceiverDto>

    @GET("api/notifications/unread-count")
    suspend fun getUnreadCount(): Response<UnreadCountResponse>

    @POST("api/notifications/read")
    suspend fun markAsRead(@Body request: MarkReadRequest): Response<Unit>
}
