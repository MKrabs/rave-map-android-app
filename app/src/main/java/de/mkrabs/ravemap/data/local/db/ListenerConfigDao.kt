package de.mkrabs.ravemap.data.local.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ListenerConfigDao {

    @Query("SELECT * FROM listener_configs")
    fun getAll(): Flow<List<ListenerConfigEntity>>

    @Query("SELECT * FROM listener_configs WHERE id = :id")
    suspend fun getById(id: Long): ListenerConfigEntity?

    @Query("SELECT * FROM listener_configs WHERE packageName = :packageName AND enabled = 1")
    suspend fun getEnabledByPackageName(packageName: String): List<ListenerConfigEntity>

    @Insert
    suspend fun insert(config: ListenerConfigEntity): Long

    @Update
    suspend fun update(config: ListenerConfigEntity)

    @Delete
    suspend fun delete(config: ListenerConfigEntity)
}
