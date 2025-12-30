package mg.giga.launcher

import android.app.Application
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.provider.Settings
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import mg.giga.launcher.apps.FakePhone
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w375dp-h760dp")
class MainActivityTest {
    private val application = ApplicationProvider.getApplicationContext<Application>()
    private val installDialer = object : ExternalResource() {
        override fun before() {
            FakePhone(application).installDefaultDialer("org.dialer", "Phone", ColorDrawable(Color.GREEN))
        }
    }
    private val screen = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(installDialer).around(screen)

    @Test
    fun `phone is carried on first start and equip opens it`() {
        tapPhone()
        screen.onNodeWithText("Equip").performClick()

        assertEquals("org.dialer", shadowOf(application).nextStartedActivity.component?.packageName)
    }

    @Test
    fun `a dropped item comes back with undo`() {
        tapPhone()
        screen.onNodeWithText("Drop").performClick()
        screen.onNodeWithContentDescription("Slot 1, empty").assertIsDisplayed()

        screen.onNodeWithText("Undo").performClick()

        screen.onNodeWithContentDescription("Slot 1, Phone").assertIsDisplayed()
    }

    @Test
    fun `storage opens and closes`() {
        screen.onNodeWithText("Storage").performClick()
        screen.onNodeWithText("Back").performClick()

        screen.onNodeWithText("Last used").assertIsDisplayed()
    }

    @Test
    fun `exit lets the user choose another home app`() {
        screen.onNodeWithText("Exit").performClick()

        assertEquals(Settings.ACTION_HOME_SETTINGS, shadowOf(application).nextStartedActivity.action)
    }

    @Test
    fun `inspect shows the item in 3d and equip still opens it`() {
        tapPhone()
        screen.onNodeWithText("Inspect").performClick()
        screen.onNodeWithContentDescription("3D view of Phone").assertIsDisplayed()

        screen.onNodeWithContentDescription("Turn left").performClick()
        screen.onNodeWithText("Equip").performClick()

        assertEquals("org.dialer", shadowOf(application).nextStartedActivity.component?.packageName)
    }

    @Test
    fun `an item can be renamed`() {
        tapPhone()
        screen.onNodeWithText("Edit").performClick()
        screen.onNodeWithContentDescription("Name").performTextReplacement("Radio")
        screen.onNodeWithText("Save").performClick()

        screen.onNodeWithContentDescription("Slot 1, Radio").assertIsDisplayed()
    }

    @Test
    fun `setup changes the name on the portrait`() {
        screen.onNodeWithText("Setup").performClick()
        screen.onNodeWithContentDescription("Your name").performTextReplacement("Giga")
        screen.onNodeWithText("Done").performClick()

        screen.onNodeWithText("Giga").assertIsDisplayed()
    }

    private fun tapPhone() {
        screen.waitUntilAtLeastOneExists(hasContentDescription("Slot 1, Phone"), timeoutMillis = 5_000)
        screen.onNodeWithContentDescription("Slot 1, Phone").performClick()
    }
}
