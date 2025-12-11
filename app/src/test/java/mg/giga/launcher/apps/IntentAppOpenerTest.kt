package mg.giga.launcher.apps

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class IntentAppOpenerTest {
    private val application = ApplicationProvider.getApplicationContext<Application>()
    private val appOpener = IntentAppOpener(application)

    @Test
    fun `the chosen app is opened`() {
        val mapsId = FakePhone(application).install("org.maps", "Maps")

        assertTrue(appOpener.open(mapsId))
        assertEquals("org.maps", shadowOf(application).nextStartedActivity.component?.packageName)
    }

    @Test
    fun `an uninstalled app is reported instead of crashing`() {
        shadowOf(application).checkActivities(true)

        assertFalse(appOpener.open(AppId("org.gone/org.gone.MainActivity")))
        assertFalse(appOpener.open(AppId("not a valid id")))
    }
}
