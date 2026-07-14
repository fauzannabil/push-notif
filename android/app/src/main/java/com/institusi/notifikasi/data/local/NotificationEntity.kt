package com.institusi.notifikasi.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val body: String,
    val type: String,
    val referenceId: String?,
    val status: String,
    val createdAt: String,
    val readAt: String?,
)
