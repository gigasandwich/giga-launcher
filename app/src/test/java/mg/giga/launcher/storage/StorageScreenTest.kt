package mg.giga.launcher.storage

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.items.Hiding
import mg.giga.launcher.items.Item
import mg.giga.launcher.items.ItemPicture
import mg.giga.launcher.navigation.LauncherScreen
import mg.giga.launcher.navigation.StorageTab
import mg.giga.launcher.ui.theme.GigalauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w375dp-h760dp")
class StorageScreenTest {
    private val camera = itemNamed("Camera")
    private val maps = itemNamed("Maps")
    private val secret = itemNamed("Secret").copy(hiding = Hiding.BehindCombination(camera.id, maps.id))
    private val pickedUpApps = mutableListOf<AppId>()
    private val droppedApps = mutableListOf<AppId>()

    @get:Rule
    val screen = createComposeRule()

    @Test
    fun `an app can be picked up`() {
        showStorage()

        screen.onNodeWithContentDescription("Carry Maps").performClick()

        assertEquals(listOf(maps.id), pickedUpApps)
    }

    @Test
    fun `a carried app can be dropped`() {
        showStorage()

        screen.onNodeWithContentDescription("Drop Camera").performClick()

        assertEquals(listOf(camera.id), droppedApps)
    }

    @Test
    fun `searching hides the other apps`() {
        showStorage()

        screen.onNodeWithContentDescription("Search your apps").performTextInput("map")

        screen.onNodeWithText("Maps").assertExists()
        screen.onNodeWithText("Camera").assertDoesNotExist()
    }

    @Test
    fun `a search without results says so`() {
        showStorage()

        screen.onNodeWithContentDescription("Search your apps").performTextInput("xyz")

        screen.onNodeWithText("No app matches that.").assertExists()
    }

    @Test
    fun `hidden apps are never in the main list`() {
        showStorage()

        screen.onNodeWithText("Secret").assertDoesNotExist()
    }

    @Test
    fun `the hidden tab needs the code`() {
        showStorage(LauncherScreen.Storage(tab = StorageTab.Hidden))

        screen.onNodeWithText("Secret").assertDoesNotExist()
        screen.onNodeWithText("Enter code to see them").assertExists()
    }

    @Test
    fun `after the code the hidden tab lists the apps`() {
        showStorage(LauncherScreen.Storage(tab = StorageTab.Hidden, areHiddenAppsVisible = true))

        screen.onNodeWithText("Secret").assertExists()
        screen.onNodeWithText("Out of sight. Opens with Camera + Maps.").assertExists()
    }

    private fun showStorage(openedScreen: LauncherScreen.Storage = LauncherScreen.Storage()) = screen.setContent {
        GigalauncherTheme {
            StorageScreen(
                screen = openedScreen,
                items = listOf(camera, maps, secret),
                inventory = Inventory().pickUp(camera.id),
                combos = emptyList(),
                actions = StorageActions(onPickUp = pickedUpApps::add, onDrop = droppedApps::add),
            )
        }
    }

    private fun itemNamed(name: String) = Item(AppId(name), name, ItemPicture.AppIcon(AppId(name)))
}
