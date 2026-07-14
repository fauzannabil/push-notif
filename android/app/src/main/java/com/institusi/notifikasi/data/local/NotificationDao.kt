package com.institusi.notifikasi.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {

    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<NotificationEntity>>

    @Query("SELECT * FROM notifications WHERE id = :id")
    suspend fun getById(id: Int): NotificationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<NotificationEntity>)

    @Query("UPDATE notifications SET status = 'read', readAt = :readAt WHERE id = :id")
    suspend fun markRead(id: Int, readAt: String)

    @Query("SELECT COUNT(*) FROM notifications WHERE status != 'read'")
    fun observeUnreadCount(): Flow<Int>

    @Query("DELETE FROM notifications")
    suspend fun clear()
}
