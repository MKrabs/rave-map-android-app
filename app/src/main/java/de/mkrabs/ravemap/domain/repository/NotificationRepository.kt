package de.mkrabs.ravemap.domain.repository

import de.mkrabs.ravemap.domain.model.CapturedNotification
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun getNotifications(): Flow<List<CapturedNotification>>
    fun getNotificationsForListener(listenerId: Long): Flow<List<CapturedNotification>>
    suspend fun captureNotification(notification: CapturedNotification): Long
    suspend fun markSent(id: Long)
    suspend fun markFailed(id: Long, error: String)
    suspend fun getUnsentNotifications(): List<CapturedNotification>
    suspend fun cleanOldNotifications(retentionDays: Int)
}
