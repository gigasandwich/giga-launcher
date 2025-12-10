package mg.giga.launcher.icons

class PixelImage(val argbColors: IntArray, val sideLength: Int) {
    init {
        require(argbColors.size == sideLength * sideLength) {
            "A $sideLength x $sideLength image can't have ${argbColors.size} pixels"
        }
    }

    fun mapPixels(transformPixel: (argbColor: Int, column: Int, row: Int) -> Int): PixelImage {
        val transformedColors = IntArray(argbColors.size) { pixelIndex ->
            transformPixel(argbColors[pixelIndex], pixelIndex % sideLength, pixelIndex / sideLength)
        }
        return PixelImage(transformedColors, sideLength)
    }

    fun colorAt(column: Int, row: Int): Int = argbColors[row * sideLength + column]
}
