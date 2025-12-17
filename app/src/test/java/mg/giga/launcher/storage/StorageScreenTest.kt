package mg.giga.launcher.storage

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.InstalledApp
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.ui.theme.GigalauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class StorageScreenTest {
    private val camera = InstalledApp(AppId("camera"), "Camera")
    private val maps = InstalledApp(AppId("maps"), "Maps")
    private val pickedUpApps = mutableListOf<AppId>()

    @get:Rule
    val screen = createComposeRule()

    @Before
    fun openStorageCarryingCamera() {
        screen.setContent {
            GigalauncherTheme {
                StorageScreen(
                    installedApps = listOf(camera, maps),
                    inventory = Inventory().pickUp(camera.id),
                    iconLoader = { null },
                    onPickUp = pickedUpApps::add,
                    onClose = {},
                )
            }
        }
    }

    @Test
    fun `an app can be picked up`() {
        screen.onNodeWithContentDescription("Pick up Maps").performClick()

        assertEquals(listOf(maps.id), pickedUpApps)
    }

    @Test
    fun `a carried app can't be picked up again`() {
        screen.onNodeWithContentDescription("Camera is carried").assertIsNotEnabled()
    }

    @Test
    fun `searching hides the other apps`() {
        screen.onNodeWithContentDescription("Search apps").performTextInput("map")

        screen.onNodeWithText("Maps").assertExists()
        screen.onNodeWithText("Camera").assertDoesNotExist()
    }

    @Test
    fun `a search without results says so`() {
        screen.onNodeWithContentDescription("Search apps").performTextInput("xyz")

        screen.onNodeWithText("No app found.").assertExists()
    }
}
