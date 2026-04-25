package de.mkrabs.ravemap.domain.model

data class CapturedNotification(
    val id: Long = 0,
    val listenerConfigId: Long? = null,
    val packageName: String,
    val notificationKey: String,
    val title: String? = null,
    val content: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val sentToBackend: Boolean = false,
    val backendError: String? = null
)
