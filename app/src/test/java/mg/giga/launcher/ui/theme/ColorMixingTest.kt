package mg.giga.launcher.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class ColorMixingTest {
    @Test
    fun `mixing keeps the requested share of the original color`() {
        val darkGray = Color.White.mixWith(Color.Black, shareKept = 0.25f)

        assertEquals(0.25f, darkGray.red, 0.01f)
    }

    @Test
    fun `keeping everything or nothing gives one of the two colors`() {
        assertEquals(Color.White, Color.White.mixWith(Color.Black, shareKept = 1f))
        assertEquals(Color.Black, Color.White.mixWith(Color.Black, shareKept = 0f))
    }
}
