package de.mkrabs.ravemap.domain.repository

import de.mkrabs.ravemap.domain.model.ListenerConfig
import kotlinx.coroutines.flow.Flow

interface ListenerRepository {
    fun getListeners(): Flow<List<ListenerConfig>>
    suspend fun getListenerById(id: Long): ListenerConfig?
    suspend fun addListener(config: ListenerConfig): Long
    suspend fun updateListener(config: ListenerConfig)
    suspend fun deleteListener(config: ListenerConfig)
    suspend fun getEnabledListenersForPackage(packageName: String): List<ListenerConfig>
}
