package de.mkrabs.ravemap.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request body for POST /api/ravemap/add-events
 */
@Serializable
data class AddEventsRequest(
    val text: String,
)

/**
 * A single event returned by the backend after LLM processing.
 */
@Serializable
data class AddEventsResultItem(
    val name: String,
    val date: String? = null,
    @SerialName("end_date") val endDate: String? = null,
    val venue: String? = null,
    val city: String? = null,
    val artists: List<String> = emptyList(),
    val description: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val duplicate: Boolean = false,
    @SerialName("duplicate_id") val duplicateId: String? = null,
    val saved: Boolean = false,
    @SerialName("record_id") val recordId: String? = null,
    val error: String? = null,
)

/**
 * Response body from POST /api/ravemap/add-events
 */
@Serializable
data class AddEventsResponse(
    val success: Boolean,
    val events: List<AddEventsResultItem> = emptyList(),
    val error: String? = null,
)
