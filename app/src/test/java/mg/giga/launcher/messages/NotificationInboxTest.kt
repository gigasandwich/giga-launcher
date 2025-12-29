package mg.giga.launcher.messages

import android.app.Application
import android.app.Notification
import android.os.Process
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class NotificationInboxTest {
    private val application = ApplicationProvider.getApplicationContext<Application>()
    private val inbox = NotificationInbox()

    @Test
    fun `every message of a conversation is listed with its sender`() {
        val conversation = NotificationCompat.MessagingStyle(Person.Builder().setName("Me").build())
            .addMessage("Hello", 1, Person.Builder().setName("Rebecca").build())
            .addMessage("Come here", 2, Person.Builder().setName("Barry").build())

        inbox.update(listOf(waiting(newNotification().setStyle(conversation).build())))

        assertEquals(listOf("Rebecca" to "Hello", "Barry" to "Come here"), inbox.messages.value.map { it.sender to it.text })
        assertEquals(listOf(1L, 2L), inbox.messages.value.map { it.receivedAtMillis })
    }

    @Test
    fun `music players and group headers are not messages`() {
        val musicPlayer = newNotification().setContentTitle("Song").setOngoing(true).build()
        val groupHeader = newNotification().setContentTitle("2 chats").setGroup("chats").setGroupSummary(true).build()

        inbox.update(listOf(waiting(musicPlayer), waiting(groupHeader)))

        assertEquals(emptyList<WaitingMessage>(), inbox.messages.value)
    }

    private fun newNotification() = NotificationCompat.Builder(application, "chat").setSmallIcon(android.R.drawable.ic_dialog_email)

    private fun waiting(notification: Notification) = StatusBarNotification(
        "org.chat", "org.chat", 1, null, 0, 0, 0, notification, Process.myUserHandle(), 0L,
    )
}
