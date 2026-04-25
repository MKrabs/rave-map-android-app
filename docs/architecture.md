# RaveMap Architecture

## Overview
RaveMap listens to notifications (and future sources) from user-selected apps, filters them by whitelist/blacklist keywords, stores them locally, and forwards them to a backend.

## Tech Stack
- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Navigation:** Compose Navigation with adaptive 2-pane layout
- **Persistence:** Room Database
- **Architecture:** MVVM + Repository pattern + Use Cases
- **DI:** Manual (constructor injection) — Hilt can be added later
- **Async:** Kotlin Coroutines + Flow

## Package Structure
```
de.mkrabs.ravemap/
├── data/
│   ├── local/
│   │   ├── db/          # Room database, entities, DAOs
│   │   └── AppDatabase.kt
│   └── repository/      # Repository implementations
├── domain/
│   ├── model/           # Domain models
│   ├── repository/      # Repository interfaces
│   └── usecase/         # Use cases
├── service/
│   └── RaveNotificationListenerService.kt
├── ui/
│   ├── navigation/      # NavHost, routes, adaptive shell
│   ├── listeners/       # Listeners screen (list + carousel)
│   ├── addlistener/     # Add listener flow screens
│   └── theme/           # Material 3 theme
├── util/                # Extensions, constants
└── MainActivity.kt
```

## Data Flow
```
App Notification
  → Android NotificationListenerService
  → Filter (whitelist/blacklist check)
  → Room DB (CapturedNotification entity)
  → Repository.sendToBackend() [stubbed]
  → Update UI via Flow
```

## Key Entities

### ListenerConfig
- id: Long (PK)
- type: ListenerType (NOTIFICATION)
- packageName: String (e.g., "com.whatsapp")
- appName: String
- filterMode: FilterMode (WHITELIST | BLACKLIST)
- keywords: List<String>
- enabled: Boolean
- createdAt: Long

### CapturedNotification
- id: Long (PK)
- listenerConfigId: Long (FK)
- packageName: String
- title: String?
- content: String?
- timestamp: Long
- sentToBackend: Boolean
- backendError: String?

## Screens

### 1. Listeners (main)
- Top: Horizontal carousel of listened apps (icons)
- FAB (+): Navigate to Add Listener
- Body: LazyColumn of CapturedNotification cards showing:
  - App icon (from packageName)
  - Title + content
  - Timestamp
  - Status icon (sent/failed)

### 2. Add Listener (new Activity)
- Step 1: Select listener type (only "Notifications" for now)
- Step 2: Pick app from installed apps list
- Step 3: Configure filter mode + keywords
- Save → returns to Listeners screen

## 2-Pane Adaptive Layout
- Compact: Bottom nav with destinations
- Medium (w600dp): Navigation rail
- Expanded (w1240dp): Permanent navigation drawer

## Backend Integration (Stubbed)
- BackendApi interface with `suspend fun sendNotification(notification): Result<Unit>`
- FakeBackendApi that randomly succeeds/fails for testing
- Real implementation to be added later via Retrofit/Ktor
