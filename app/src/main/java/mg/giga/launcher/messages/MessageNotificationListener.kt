package mg.giga.launcher.messages

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import mg.giga.launcher.LauncherApplication

class MessageNotificationListener : NotificationListenerService() {
    private val inbox by lazy { (application as LauncherApplication).appContainer.notificationInbox }

    override fun onListenerConnected() = refresh()

    override fun onListenerDisconnected() = inbox.update(emptyList())

    override fun onNotificationPosted(newNotification: StatusBarNotification?) = refresh()

    override fun onNotificationRemoved(removedNotification: StatusBarNotification?) = refresh()

    private fun refresh() {
        try {
            inbox.update(activeNotifications.orEmpty().toList())
        } catch (_: SecurityException) {
            inbox.update(emptyList())
        }
    }
}
