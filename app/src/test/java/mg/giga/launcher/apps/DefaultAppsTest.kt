package mg.giga.launcher.apps

import org.junit.Assert.assertEquals
import org.junit.Test

class DefaultAppsTest {
    private val messages = AppId("messages")
    private val messenger = AppId("messenger")
    private val maps = AppId("maps")
    private val defaultApps = DefaultApps(
        phoneDefaults = mapOf(AppRole.Messages to messages),
        userChoices = mapOf(AppRole.Messages to messenger),
    )

    @Test
    fun `the messages item opens the messaging app the user prefers`() {
        assertEquals(messenger, defaultApps.findAppToOpen(messages))
    }

    @Test
    fun `other apps open themselves`() {
        assertEquals(maps, defaultApps.findAppToOpen(maps))
        assertEquals(messenger, defaultApps.findAppToOpen(messenger))
    }

    @Test
    fun `without a choice the item opens its own app`() {
        assertEquals(messages, defaultApps.copy(userChoices = emptyMap()).findAppToOpen(messages))
    }
}
