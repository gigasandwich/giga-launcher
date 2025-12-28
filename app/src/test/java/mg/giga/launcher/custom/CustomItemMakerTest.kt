package mg.giga.launcher.custom

import mg.giga.launcher.apps.AppId
import mg.giga.launcher.items.CustomAction
import mg.giga.launcher.state.LauncherFixture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CustomItemMakerTest {
    private val launcher = LauncherFixture()
    private val maker = CustomItemMaker(launcher.settings, launcher.inventory, createId = { "1" })
    private val tea = NewItem("Tea", "Not too long.", "tea.png", ActionType.Timer, " 4 ")
    private val customItems get() = launcher.settings.value.value?.customItems.orEmpty()

    @Test
    fun `a new item is saved and carried`() {
        assertNull(maker.create(tea))

        assertEquals(CustomAction.StartTimer(minutes = 4), customItems.single().action)
        assertEquals(AppId("custom:1"), launcher.savedInventory?.slots?.first())
    }

    @Test
    fun `unfinished items are explained`() {
        assertEquals("Give it a name.", maker.create(tea.copy(name = " ")))
        assertEquals("Add a picture for it.", maker.create(tea.copy(pictureFileName = null)))
        assertEquals("Minutes go from 1 to 1440.", maker.create(tea.copy(actionDetails = "soon")))
        assertEquals("Say what it does.", maker.create(tea.copy(actionType = ActionType.Link, actionDetails = "")))
        assertEquals(0, customItems.size)
    }

    @Test
    fun `a deleted item leaves nothing behind`() {
        maker.create(tea)

        maker.delete(AppId("custom:1"))

        assertEquals(0, customItems.size)
        assertEquals(true, launcher.savedInventory?.slots?.all { it == null })
    }
}
