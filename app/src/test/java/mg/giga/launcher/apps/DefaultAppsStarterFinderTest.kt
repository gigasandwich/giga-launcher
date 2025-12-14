package mg.giga.launcher.apps

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DefaultAppsStarterFinderTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val phone = FakePhone(context)
    private val starterAppFinder = DefaultAppsStarterFinder(context.packageManager)

    @Test
    fun `the default phone app is a starter app`() {
        val dialerId = phone.installDefaultDialer("org.dialer", "Phone")
        val mapsId = phone.install("org.maps", "Maps")

        val starterApps = starterAppFinder.findStarterApps(
            listOf(InstalledApp(mapsId, "Maps"), InstalledApp(dialerId, "Phone")),
        )

        assertEquals(listOf(dialerId), starterApps)
    }

    @Test
    fun `a phone without default apps has no starter apps`() {
        assertEquals(emptyList<AppId>(), starterAppFinder.findStarterApps(emptyList()))
    }
}
