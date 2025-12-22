package mg.giga.launcher.items

import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.InstalledApp
import mg.giga.launcher.settings.LauncherSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemTest {
    private val chat = InstalledApp(AppId("chat"), "Chat", category = "Social")
    private val calculatorId = AppId("calculator")

    @Test
    fun `an untouched app keeps its own name and icon`() {
        val item = createItems(listOf(chat), LauncherSettings()).single()

        assertEquals("Chat", item.name)
        assertEquals("Social.", item.description)
        assertEquals(ItemPicture.AppIcon(chat.id), item.picture)
        assertFalse(item.needsCode)
    }

    @Test
    fun `the user can rename an app`() {
        val item = chatWith(ItemChanges(name = "Letters", asksForCode = true))

        assertEquals("Letters", item.name)
        assertTrue(item.needsCode)
        assertFalse(item.isHidden)
    }

    @Test
    fun `a disguised app shows the disguise but remembers who it is`() {
        val disguise = Disguise("Calculator", "Adds things up.", ItemPicture.AppIcon(calculatorId), calculatorId)

        val item = chatWith(ItemChanges(hiding = Hiding.BehindCode(disguise)))

        assertEquals("Calculator", item.name)
        assertEquals("Chat", item.realName)
        assertEquals(calculatorId, item.imitatedAppId)
        assertTrue(item.needsCode)
    }

    @Test
    fun `an app behind a combination stays out of sight without a code`() {
        val item = chatWith(ItemChanges(hiding = Hiding.BehindCombination(AppId("phone"), AppId("music"))))

        assertTrue(item.isOutOfSight)
        assertFalse(item.needsCode)
    }

    private fun chatWith(changes: ItemChanges) =
        createItems(listOf(chat), LauncherSettings(itemChanges = mapOf(chat.id to changes))).single()
}
