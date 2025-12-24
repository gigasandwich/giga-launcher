package mg.giga.launcher.apps

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DefaultAppFinderTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val phone = FakePhone(context)
    private val defaultAppFinder = DefaultAppFinder(context.packageManager)

    @Test
    fun `the default dialer has the phone role and is a starter app`() {
        val dialerId = phone.installDefaultDialer("org.dialer", "Phone")
        val mapsId = phone.install("org.maps", "Maps")
        val installedApps = listOf(InstalledApp(mapsId, "Maps"), InstalledApp(dialerId, "Phone"))

        assertEquals(mapOf(AppRole.Phone to dialerId), defaultAppFinder.findRoleApps(installedApps))
        assertEquals(listOf(dialerId), defaultAppFinder.findStarterApps(installedApps))
    }

    @Test
    fun `a phone without default apps has no starter apps`() {
        assertEquals(emptyList<AppId>(), defaultAppFinder.findStarterApps(emptyList()))
    }
}
