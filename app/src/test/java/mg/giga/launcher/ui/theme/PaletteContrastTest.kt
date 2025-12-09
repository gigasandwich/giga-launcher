package mg.giga.launcher.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import mg.giga.launcher.battery.BatteryCondition
import org.junit.Assert.assertTrue
import org.junit.Test

private const val MINIMUM_READABLE_CONTRAST = 4.5f

class PaletteContrastTest {
    private val palette = Palette.DrownedArchive

    @Test
    fun `text is readable on every surface`() {
        val surfaces = listOf(palette.background, palette.darkPanel, palette.panel, palette.accent)

        surfaces.forEach { surface -> assertReadable(palette.text, surface) }
    }

    @Test
    fun `secondary text is readable on dark panels`() {
        assertReadable(palette.secondaryText, palette.darkPanel)
    }

    @Test
    fun `battery colors are readable on the background`() {
        BatteryCondition.entries.forEach { condition ->
            assertReadable(condition.color, palette.background)
        }
    }

    private fun assertReadable(textColor: Color, surfaceColor: Color) {
        val contrast = contrastBetween(textColor, surfaceColor)
        assertTrue(
            "$textColor on $surfaceColor has a contrast of $contrast",
            contrast >= MINIMUM_READABLE_CONTRAST,
        )
    }

    private fun contrastBetween(firstColor: Color, secondColor: Color): Float {
        val lighterLuminance = maxOf(firstColor.luminance(), secondColor.luminance())
        val darkerLuminance = minOf(firstColor.luminance(), secondColor.luminance())
        return (lighterLuminance + 0.05f) / (darkerLuminance + 0.05f)
    }
}
