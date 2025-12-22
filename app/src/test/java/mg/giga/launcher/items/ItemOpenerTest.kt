package mg.giga.launcher.items

import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.AppRole
import mg.giga.launcher.apps.DefaultApps
import org.junit.Assert.assertEquals
import org.junit.Test

class ItemOpenerTest {
    private val messages = AppId("messages")
    private val messenger = AppId("messenger")
    private val events = mutableListOf<String>()
    private val itemOpener = ItemOpener(
        appOpener = { appId -> events += "app ${appId.value}"; appId != AppId("gone") },
        linkOpener = { address -> events += "link $address"; true },
        timerStarter = { minutes, label -> events += "timer $minutes $label"; true },
    )

    @Test
    fun `an app item opens the preferred app of its role`() {
        val defaultApps = DefaultApps(
            phoneDefaults = mapOf(AppRole.Messages to messages),
            userChoices = mapOf(AppRole.Messages to messenger),
        )

        assertEquals(OpeningResult.Opened, itemOpener.open(itemWith(messages), defaultApps))
        assertEquals(listOf("app messenger"), events)
    }

    @Test
    fun `an uninstalled app is unavailable`() {
        assertEquals(OpeningResult.Unavailable, itemOpener.open(itemWith(AppId("gone")), DefaultApps()))
    }

    @Test
    fun `custom items do what the user chose`() {
        itemOpener.open(itemWith(AppId("wiki"), CustomAction.OpenLink("example.org")), DefaultApps())
        itemOpener.open(itemWith(AppId("tea"), CustomAction.StartTimer(minutes = 4)), DefaultApps())
        val noteResult = itemOpener.open(itemWith(AppId("diary"), CustomAction.ReadNote("Buy milk")), DefaultApps())

        assertEquals(listOf("link example.org", "timer 4 tea"), events)
        assertEquals(OpeningResult.ShowsNote("Buy milk"), noteResult)
    }

    @Test
    fun `links are always opened as web pages`() {
        assertEquals("https://example.org", normalizeWebAddress(" example.org "))
        assertEquals("http://example.org", normalizeWebAddress("http://example.org"))
        assertEquals("https://file:///data", normalizeWebAddress("file:///data"))
    }

    private fun itemWith(itemId: AppId, action: CustomAction? = null) =
        Item(itemId, itemId.value, ItemPicture.AppIcon(itemId), customAction = action)
}
