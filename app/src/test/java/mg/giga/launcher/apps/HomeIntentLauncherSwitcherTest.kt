package mg.giga.launcher.apps

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class HomeIntentLauncherSwitcherTest {
    private val application = ApplicationProvider.getApplicationContext<Application>()
    private val phone = FakePhone(application)
    private var settingsOpenedCount = 0
    private val launcherSwitcher = HomeIntentLauncherSwitcher(application) { settingsOpenedCount++ }

    @Test
    fun `exit goes to the launcher the user chose`() {
        phone.installLauncher("org.first", "First")
        val secondId = phone.installLauncher("org.second", "Second")

        launcherSwitcher.switchTo(secondId)

        assertEquals("org.second", shadowOf(application).nextStartedActivity.component?.packageName)
    }

    @Test
    fun `a launcher that was uninstalled is replaced by another one`() {
        phone.installLauncher("org.first", "First")

        launcherSwitcher.switchTo(AppId("org.gone/org.gone.Home"))

        assertEquals("org.first", shadowOf(application).nextStartedActivity.component?.packageName)
    }

    @Test
    fun `this launcher and the phone settings are not in the list`() {
        phone.installLauncher("com.android.settings", "Settings")
        phone.installLauncher("org.first", "First")

        assertEquals(listOf("First"), launcherSwitcher.findOtherLaunchers().map { it.name })
    }

    @Test
    fun `without another launcher the phone settings open`() {
        launcherSwitcher.switchTo(null)

        assertEquals(1, settingsOpenedCount)
        assertNull(shadowOf(application).nextStartedActivity)
    }
}
