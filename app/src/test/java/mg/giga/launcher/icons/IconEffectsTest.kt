package mg.giga.launcher.icons

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

private const val WHITE = 0xFFFFFFFF.toInt()
private const val BLACK = 0xFF000000.toInt()
private const val GRAY = 0xFF808080.toInt()
private const val RED = 0xFFFF0000.toInt()

class IconEffectsTest {
    @Test
    fun `scanlines darken every fourth row`() {
        val image = Scanlines(darkRowBrightness = 0.5f).applyTo(imageOf(sideLength = 8) { _, _ -> GRAY })

        val darkRows = (0 until 8).filter { row -> image.colorAt(0, row).redChannel == 64 }
        assertEquals(listOf(3, 7), darkRows)
    }

    @Test
    fun `scanlines never go past full brightness`() {
        val image = Scanlines().applyTo(imageOf(sideLength = 4) { _, _ -> WHITE })

        assertEquals(WHITE, image.colorAt(0, 0))
    }

    @Test
    fun `red channel moves one pixel to the right`() {
        val redSecondColumn = imageOf(sideLength = 4) { column, _ -> if (column == 1) RED else BLACK }

        val image = RedChannelShift().applyTo(redSecondColumn)

        assertEquals(listOf(BLACK, BLACK, RED, BLACK), (0 until 4).map { column -> image.colorAt(column, 0) })
    }

    @Test
    fun `half transparent pixels become fully visible or fully transparent`() {
        val image = HardEdges(highestTransparentAlpha = 110).applyTo(
            imageOf(sideLength = 2) { column, _ -> if (column == 0) 0x40808080 else 0xC0808080.toInt() },
        )

        assertEquals(0, image.colorAt(0, 0).alphaChannel)
        assertEquals(255, image.colorAt(1, 0).alphaChannel)
    }

    @Test
    fun `gray is drawn as a pattern of the two nearest shades`() {
        val image = LimitedColors(stepsPerChannel = 3).applyTo(imageOf(sideLength = 8) { _, _ -> GRAY })

        assertEquals(setOf(85, 170), image.argbColors.map { it.redChannel }.toSet())
    }

    @Test
    fun `limiting colors keeps black and white pure`() {
        val whiteImage = LimitedColors().applyTo(imageOf(sideLength = 4) { _, _ -> WHITE })
        val blackImage = LimitedColors().applyTo(imageOf(sideLength = 4) { _, _ -> BLACK })

        assertTrue(whiteImage.argbColors.all { it == WHITE })
        assertTrue(blackImage.argbColors.all { it == BLACK })
    }

    @Test
    fun `old television effect leaves the original image unchanged`() {
        val originalImage = imageOf(sideLength = 4) { _, _ -> GRAY }

        OldTelevisionEffect.applyTo(originalImage)

        assertArrayEquals(IntArray(16) { GRAY }, originalImage.argbColors)
    }

    @Test
    fun `an image that is not square is refused`() {
        assertThrows(IllegalArgumentException::class.java) { PixelImage(IntArray(10), sideLength = 4) }
    }

    private fun imageOf(sideLength: Int, colorAt: (column: Int, row: Int) -> Int) = PixelImage(
        argbColors = IntArray(sideLength * sideLength) { pixelIndex ->
            colorAt(pixelIndex % sideLength, pixelIndex / sideLength)
        },
        sideLength = sideLength,
    )
}
