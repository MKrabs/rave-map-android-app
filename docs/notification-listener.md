# Notification Listener Service

## How It Works
Android's `NotificationListenerService` receives callbacks for all notifications posted/removed system-wide, once the user grants permission in Settings > Notification Access.

## Permission Flow
1. Check if `NotificationListenerService` is enabled for our app
2. If not, prompt user with explanation dialog
3. Open `Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS`
4. On return, verify permission granted

## Implementation: RaveNotificationListenerService
- Extends `NotificationListenerService`
- `onNotificationPosted(sbn)`:
  1. Extract packageName from `sbn.packageName`
  2. Query Room for matching `ListenerConfig` (by packageName + enabled)
  3. If no config matches → ignore
  4. Extract title/content from `sbn.notification.extras`
  5. Apply keyword filter (whitelist: must contain at least one keyword; blacklist: must not contain any)
  6. If passes filter → insert `CapturedNotification` into Room
  7. Trigger backend send (fire-and-forget coroutine)

## Declared in AndroidManifest.xml
```xml
<service
    android:name=".service.RaveNotificationListenerService"
    android:permission="android.permission.BIND_NOTIFICATION_LISTENER_SERVICE"
    android:exported="false">
    <intent-filter>
        <action android:name="android.service.notification.NotificationListenerService" />
    </intent-filter>
</service>
```

## Known Limitations
- Service can be killed by system → Room DB ensures no data loss
- Notification content may be null for some apps (e.g., "content hidden")
- Some apps use BigTextStyle which needs `Notification.EXTRA_BIG_TEXT` fallback
