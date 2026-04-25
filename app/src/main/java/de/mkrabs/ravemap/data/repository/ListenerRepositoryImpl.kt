package de.mkrabs.ravemap.data.repository

import de.mkrabs.ravemap.data.local.db.ListenerConfigDao
import de.mkrabs.ravemap.data.local.db.ListenerConfigEntity
import de.mkrabs.ravemap.domain.model.FilterMode
import de.mkrabs.ravemap.domain.model.ListenerConfig
import de.mkrabs.ravemap.domain.model.ListenerType
import de.mkrabs.ravemap.domain.repository.ListenerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ListenerRepositoryImpl(
    private val dao: ListenerConfigDao
) : ListenerRepository {

    override fun getListeners(): Flow<List<ListenerConfig>> {
        return dao.getAll().map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun getListenerById(id: Long): ListenerConfig? {
        return dao.getById(id)?.toDomain()
    }

    override suspend fun addListener(config: ListenerConfig): Long {
        return dao.insert(config.toEntity())
    }

    override suspend fun updateListener(config: ListenerConfig) {
        dao.update(config.toEntity())
    }

    override suspend fun deleteListener(config: ListenerConfig) {
        dao.delete(config.toEntity())
    }

    override suspend fun getEnabledListenersForPackage(packageName: String): List<ListenerConfig> {
        return dao.getEnabledByPackageName(packageName).map { it.toDomain() }
    }

    private fun ListenerConfigEntity.toDomain(): ListenerConfig = ListenerConfig(
        id = id,
        type = ListenerType.valueOf(type),
        packageName = packageName,
        appName = appName,
        filterMode = FilterMode.valueOf(filterMode),
        keywords = keywords,
        enabled = enabled,
        createdAt = createdAt
    )

    private fun ListenerConfig.toEntity(): ListenerConfigEntity = ListenerConfigEntity(
        id = id,
        type = type.name,
        packageName = packageName,
        appName = appName,
        filterMode = filterMode.name,
        keywords = keywords,
        enabled = enabled,
        createdAt = createdAt
    )
}
