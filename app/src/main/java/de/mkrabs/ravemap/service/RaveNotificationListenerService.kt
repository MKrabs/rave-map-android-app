package de.mkrabs.ravemap.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import de.mkrabs.ravemap.RaveMapApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class RaveNotificationListenerService : NotificationListenerService() {

    private var scope: CoroutineScope? = null

    override fun onListenerConnected() {
        super.onListenerConnected()
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        Log.d(TAG, "Notification listener connected")
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        scope?.cancel()
        scope = null
        Log.d(TAG, "Notification listener disconnected")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        val extras = sbn.notification?.extras ?: return

        val packageName = sbn.packageName ?: return
        val key = sbn.key ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        val content = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()

        val container = (application as RaveMapApplication).container
        val useCase = container.processNotificationUseCase

        scope?.launch {
            try {
                useCase.process(packageName, key, title, content)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to process notification from $packageName", e)
            }
        }
    }

    companion object {
        private const val TAG = "RaveNotifListener"
    }
}
