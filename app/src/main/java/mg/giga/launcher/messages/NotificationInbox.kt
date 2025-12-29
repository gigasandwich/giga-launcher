package mg.giga.launcher.messages

import android.app.Notification
import android.app.PendingIntent
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class NotificationInbox : MessageInbox {
    private val mutableMessages = MutableStateFlow<List<WaitingMessage>>(emptyList())
    override val messages: StateFlow<List<WaitingMessage>> = mutableMessages.asStateFlow()

    private var openingIntents: Map<String, PendingIntent> = emptyMap()

    fun update(notifications: List<StatusBarNotification>) {
        val waitingNotifications = notifications.filter { it.isClearable && !it.isGroupSummary }
        openingIntents = waitingNotifications.mapNotNull { waiting ->
            waiting.notification.contentIntent?.let { waiting.key to it }
        }.toMap()
        mutableMessages.value = waitingNotifications.flatMap { it.toWaitingMessages() }
    }

    override fun open(message: WaitingMessage) {
        try {
            openingIntents[message.notificationKey]?.send()
        } catch (_: PendingIntent.CanceledException) {
            mutableMessages.value = messages.value.filterNot { it.notificationKey == message.notificationKey }
        }
    }

    private val StatusBarNotification.isGroupSummary: Boolean
        get() = notification.flags and Notification.FLAG_GROUP_SUMMARY != 0

    private fun StatusBarNotification.toWaitingMessages(): List<WaitingMessage> {
        val title = notification.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val conversation = NotificationCompat.MessagingStyle.extractMessagingStyleFromNotification(notification)
        if (conversation == null || conversation.messages.isEmpty()) {
            val text = notification.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
            return listOf(WaitingMessage(key, packageName, title, text, postTime)).filter { it.sender.isNotEmpty() || it.text.isNotEmpty() }
        }
        return conversation.messages.map { message ->
            WaitingMessage(
                notificationKey = key,
                packageName = packageName,
                sender = message.person?.name?.toString() ?: title,
                text = message.text?.toString().orEmpty(),
                receivedAtMillis = message.timestamp,
            )
        }
    }
}
