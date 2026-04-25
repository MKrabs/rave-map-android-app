package de.mkrabs.ravemap.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CapturedNotificationDao {

    @Query("SELECT * FROM captured_notifications")
    fun getAll(): Flow<List<CapturedNotificationEntity>>

    @Query("SELECT * FROM captured_notifications WHERE listenerConfigId = :listenerConfigId")
    fun getByListenerId(listenerConfigId: Long): Flow<List<CapturedNotificationEntity>>

    @Query("SELECT * FROM captured_notifications WHERE sentToBackend = 0")
    suspend fun getUnsent(): List<CapturedNotificationEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOrIgnore(notification: CapturedNotificationEntity): Long

    @Query("UPDATE captured_notifications SET sentToBackend = 1, backendError = NULL WHERE id = :id")
    suspend fun markSent(id: Long)

    @Query("UPDATE captured_notifications SET backendError = :error WHERE id = :id")
    suspend fun markFailed(id: Long, error: String)

    @Query("DELETE FROM captured_notifications WHERE timestamp < :timestamp")
    suspend fun deleteOlderThan(timestamp: Long)
}
