package mg.giga.launcher.apps

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.test.core.app.ApplicationProvider
import mg.giga.launcher.icons.IconEffect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PackageManagerAppIconLoaderTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val turnBlue = IconEffect { image -> image.mapPixels { _, _, _ -> Color.BLUE } }
    private val iconLoader = PackageManagerAppIconLoader(context.packageManager, turnBlue, iconSideLength = 8)

    @Test
    fun `icon effect is applied to the app icon`() {
        val mapsId = FakePhone(context).install("org.maps", "Maps", icon = ColorDrawable(Color.WHITE))

        val icon = checkNotNull(iconLoader.loadIcon(mapsId))

        assertEquals(8, icon.width)
        assertEquals(Color.BLUE, icon.getPixel(0, 0))
    }

    @Test
    fun `an uninstalled app has no icon`() {
        assertNull(iconLoader.loadIcon(AppId("org.gone/org.gone.MainActivity")))
        assertNull(iconLoader.loadIcon(AppId("not a valid id")))
    }
}
