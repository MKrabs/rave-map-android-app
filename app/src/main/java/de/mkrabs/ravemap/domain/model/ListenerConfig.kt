package de.mkrabs.ravemap.domain.model

data class ListenerConfig(
    val id: Long = 0,
    val type: ListenerType = ListenerType.NOTIFICATION,
    val packageName: String,
    val appName: String,
    val filterMode: FilterMode = FilterMode.BLACKLIST,
    val keywords: List<String> = emptyList(),
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
