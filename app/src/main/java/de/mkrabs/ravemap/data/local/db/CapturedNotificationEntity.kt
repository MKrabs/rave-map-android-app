package de.mkrabs.ravemap.data.local.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "captured_notifications",
    foreignKeys = [ForeignKey(
        entity = ListenerConfigEntity::class,
        parentColumns = ["id"],
        childColumns = ["listenerConfigId"],
        onDelete = ForeignKey.SET_NULL
    )],
    indices = [
        Index("listenerConfigId"),
        Index("packageName"),
        Index(value = ["notificationKey"], unique = true)
    ]
)
data class CapturedNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val listenerConfigId: Long?,
    val packageName: String,
    val notificationKey: String,
    val title: String?,
    val content: String?,
    val timestamp: Long = 0,
    val sentToBackend: Boolean = false,
    val backendError: String? = null
)
