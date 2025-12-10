package mg.giga.launcher.icons

import kotlin.math.roundToInt

class Scanlines(
    private val rowsPerScanline: Int = 4,
    private val darkRowBrightness: Float = 0.6f,
    private val normalRowBrightness: Float = 1.08f,
) : IconEffect {
    override fun applyTo(image: PixelImage): PixelImage = image.mapPixels { argbColor, _, row ->
        val isDarkRow = row % rowsPerScanline == rowsPerScanline - 1
        val brightness = if (isDarkRow) darkRowBrightness else normalRowBrightness
        argbColor.mapColorChannels { channelValue ->
            (channelValue * brightness).roundToInt().coerceAtMost(MAXIMUM_CHANNEL_VALUE)
        }
    }
}
