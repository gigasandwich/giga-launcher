package mg.giga.launcher.icons

import kotlin.math.roundToInt

private const val BAYER_MATRIX_SIDE_LENGTH = 4

private val BAYER_MATRIX = listOf(
    listOf(0, 8, 2, 10),
    listOf(12, 4, 14, 6),
    listOf(3, 11, 1, 9),
    listOf(15, 7, 13, 5),
)

class LimitedColors(stepsPerChannel: Int = 14) : IconEffect {
    private val stepSize = MAXIMUM_CHANNEL_VALUE.toFloat() / stepsPerChannel

    override fun applyTo(image: PixelImage): PixelImage = image.mapPixels { argbColor, column, row ->
        val ditheringThreshold = ditheringThresholdAt(column, row)
        argbColor.mapColorChannels { channelValue ->
            val nearestStep = (channelValue / stepSize + ditheringThreshold).toInt()
            (nearestStep * stepSize).roundToInt().coerceAtMost(MAXIMUM_CHANNEL_VALUE)
        }
    }

    private fun ditheringThresholdAt(column: Int, row: Int): Float {
        val matrixValue = BAYER_MATRIX[row % BAYER_MATRIX_SIDE_LENGTH][column % BAYER_MATRIX_SIDE_LENGTH]
        val matrixValueCount = BAYER_MATRIX_SIDE_LENGTH * BAYER_MATRIX_SIDE_LENGTH
        return (matrixValue + 0.5f) / matrixValueCount
    }
}
