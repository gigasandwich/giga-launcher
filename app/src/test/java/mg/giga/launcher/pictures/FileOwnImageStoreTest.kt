package mg.giga.launcher.pictures

import android.graphics.Bitmap
import android.graphics.Color
import java.io.ByteArrayOutputStream
import mg.giga.launcher.icons.IconEffect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FileOwnImageStoreTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val noEffect = IconEffect { image -> image }
    private val imageStore by lazy { FileOwnImageStore(temporaryFolder.root, noEffect) }

    @Test
    fun `a wide photo becomes a small square of its middle`() {
        val redMiddle = Bitmap.createBitmap(900, 300, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.BLUE)
            for (column in 300 until 600) for (row in 0 until 300) setPixel(column, row, Color.RED)
        }

        val fileName = checkNotNull(imageStore.saveCopy { redMiddle.toPng().inputStream() })

        val savedImage = checkNotNull(imageStore.load(fileName))
        assertEquals(96, savedImage.width)
        assertEquals(96, savedImage.height)
        assertEquals(Color.RED, savedImage.getPixel(48, 48))
        assertEquals(Color.RED, savedImage.getPixel(4, 48))
    }

    @Test
    fun `a file that is not a picture is refused`() {
        assertNull(imageStore.saveCopy { "not a picture".byteInputStream() })
        assertNull(imageStore.saveCopy { null })
    }

    @Test
    fun `pictures outside the folder can't be read`() {
        temporaryFolder.root.resolveSibling("secret.txt").writeText("secret")

        assertNull(imageStore.readBytes("../secret.txt"))
    }

    private fun Bitmap.toPng() = ByteArrayOutputStream().also { compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
}
