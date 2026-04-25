package de.mkrabs.ravemap.data.repository

import de.mkrabs.ravemap.data.local.db.CapturedNotificationDao
import de.mkrabs.ravemap.data.local.db.CapturedNotificationEntity
import de.mkrabs.ravemap.domain.model.CapturedNotification
import de.mkrabs.ravemap.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

class NotificationRepositoryImpl(
    private val dao: CapturedNotificationDao
) : NotificationRepository {

    override fun getNotifications(): Flow<List<CapturedNotification>> {
        return dao.getAll().map { entities -> entities.map { it.toDomain() } }
    }

    override fun getNotificationsForListener(listenerId: Long): Flow<List<CapturedNotification>> {
        return dao.getByListenerId(listenerId).map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun captureNotification(notification: CapturedNotification): Long {
        return dao.insertOrIgnore(notification.toEntity())
    }

    override suspend fun markSent(id: Long) {
        dao.markSent(id)
    }

    override suspend fun markFailed(id: Long, error: String) {
        dao.markFailed(id, error)
    }

    override suspend fun getUnsentNotifications(): List<CapturedNotification> {
        return dao.getUnsent().map { it.toDomain() }
    }

    override suspend fun cleanOldNotifications(retentionDays: Int) {
        val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(retentionDays.toLong())
        dao.deleteOlderThan(cutoff)
    }

    private fun CapturedNotificationEntity.toDomain(): CapturedNotification = CapturedNotification(
        id = id,
        listenerConfigId = listenerConfigId,
        packageName = packageName,
        notificationKey = notificationKey,
        title = title,
        content = content,
        timestamp = timestamp,
        sentToBackend = sentToBackend,
        backendError = backendError
    )

    private fun CapturedNotification.toEntity(): CapturedNotificationEntity = CapturedNotificationEntity(
        id = id,
        listenerConfigId = listenerConfigId,
        packageName = packageName,
        notificationKey = notificationKey,
        title = title,
        content = content,
        timestamp = timestamp,
        sentToBackend = sentToBackend,
        backendError = backendError
    )
}
