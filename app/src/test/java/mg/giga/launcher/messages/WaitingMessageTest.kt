package mg.giga.launcher.messages

import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.AppRole
import mg.giga.launcher.apps.DefaultApps
import mg.giga.launcher.items.Hiding
import mg.giga.launcher.items.Item
import mg.giga.launcher.items.ItemPicture
import org.junit.Assert.assertEquals
import org.junit.Test

class WaitingMessageTest {
    private val sms = itemOf("org.sms/org.sms.Main")
    private val messenger = itemOf("org.messenger/org.messenger.Main")
    private val messages = listOf(
        WaitingMessage("1", "org.messenger", "Rebecca", "Where are you?", receivedAtMillis = 1),
        WaitingMessage("2", "org.messenger", "Barry", "Look at this", receivedAtMillis = 2),
    )

    @Test
    fun `each item counts its own messages`() {
        assertEquals(mapOf(messenger.id to 2), countMessages(messages, listOf(sms, messenger), DefaultApps()))
    }

    @Test
    fun `the messages item counts the messaging app it opens`() {
        val defaultApps = DefaultApps(
            phoneDefaults = mapOf(AppRole.Messages to sms.id),
            userChoices = mapOf(AppRole.Messages to messenger.id),
        )

        assertEquals(messages, findMessagesOf(sms, messages, defaultApps))
    }

    @Test
    fun `locked and hidden apps never show their messages`() {
        val hidden = messenger.copy(hiding = Hiding.BehindCombination(sms.id, sms.id))

        assertEquals(emptyMap<AppId, Int>(), countMessages(messages, listOf(hidden), DefaultApps()))
        assertEquals(emptyMap<AppId, Int>(), countMessages(messages, listOf(messenger.copy(asksForCode = true)), DefaultApps()))
    }

    private fun itemOf(id: String) = Item(AppId(id), id, ItemPicture.AppIcon(AppId(id)))
}
