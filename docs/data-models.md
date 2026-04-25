# Data Models

## Room Entities

### ListenerConfigEntity
```kotlin
@Entity(tableName = "listener_configs")
data class ListenerConfigEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,            // "NOTIFICATION"
    val packageName: String,     // "com.whatsapp"
    val appName: String,         // "WhatsApp"
    val filterMode: String,      // "WHITELIST" or "BLACKLIST"
    val keywords: String,        // JSON array ["rave","underground"]
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
```

### CapturedNotificationEntity
```kotlin
@Entity(
    tableName = "captured_notifications",
    foreignKeys = [ForeignKey(
        entity = ListenerConfigEntity::class,
        parentColumns = ["id"],
        childColumns = ["listenerConfigId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("listenerConfigId")]
)
data class CapturedNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val listenerConfigId: Long,
    val packageName: String,
    val title: String?,
    val content: String?,
    val timestamp: Long = System.currentTimeMillis(),
    val sentToBackend: Boolean = false,
    val backendError: String? = null
)
```

## Domain Models

### ListenerConfig
```kotlin
data class ListenerConfig(
    val id: Long = 0,
    val type: ListenerType,
    val packageName: String,
    val appName: String,
    val filterMode: FilterMode,
    val keywords: List<String>,
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

enum class ListenerType { NOTIFICATION }
enum class FilterMode { WHITELIST, BLACKLIST }
```

### CapturedNotification
```kotlin
data class CapturedNotification(
    val id: Long = 0,
    val listenerConfigId: Long,
    val packageName: String,
    val title: String?,
    val content: String?,
    val timestamp: Long,
    val sentToBackend: Boolean = false,
    val backendError: String? = null
)
```

## Type Converters
- `StringListConverter`: converts `List<String>` ↔ JSON string for Room
