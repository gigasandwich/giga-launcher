package mg.giga.launcher.apps

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PackageManagerAppCatalogTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val phone = FakePhone(context)
    private val appCatalog = PackageManagerAppCatalog(context.packageManager, context.packageName)

    @Test
    fun `installed apps are listed by name without the launcher itself`() {
        val mapsId = phone.install("org.maps", "Maps")
        val cameraId = phone.install("org.camera", "Camera")

        assertEquals(
            listOf(InstalledApp(cameraId, "Camera"), InstalledApp(mapsId, "Maps")),
            appCatalog.findInstalledApps(),
        )
    }
}
