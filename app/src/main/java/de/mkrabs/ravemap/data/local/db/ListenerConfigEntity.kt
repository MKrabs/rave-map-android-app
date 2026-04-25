package de.mkrabs.ravemap.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

@Entity(tableName = "listener_configs")
@TypeConverters(StringListConverter::class)
data class ListenerConfigEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val packageName: String,
    val appName: String,
    val filterMode: String,
    val keywords: List<String>,
    val enabled: Boolean = true,
    val createdAt: Long = 0
)
