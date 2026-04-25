package de.mkrabs.ravemap.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [ListenerConfigEntity::class, CapturedNotificationEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(StringListConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun listenerConfigDao(): ListenerConfigDao
    abstract fun capturedNotificationDao(): CapturedNotificationDao
}
