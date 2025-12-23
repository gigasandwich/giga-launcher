package mg.giga.launcher.pictures

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.graphics.scale
import java.io.File
import java.io.InputStream
import java.util.UUID
import mg.giga.launcher.icons.IconEffect

private const val SAVED_SIDE_LENGTH = 96

interface OwnImageStore {
    fun saveCopy(readImage: () -> InputStream?): String?
    fun load(fileName: String): Bitmap?
    fun readBytes(fileName: String): ByteArray?
    fun writeBytes(bytes: ByteArray): String?
    fun deleteAll()
}

class FileOwnImageStore(private val folder: File, private val imageEffect: IconEffect) : OwnImageStore {
    override fun saveCopy(readImage: () -> InputStream?): String? {
        val originalImage = decodeSmallEnough(readImage) ?: return null
        val shortestSide = minOf(originalImage.width, originalImage.height)
        val squareImage = Bitmap.createBitmap(
            originalImage,
            (originalImage.width - shortestSide) / 2,
            (originalImage.height - shortestSide) / 2,
            shortestSide,
            shortestSide,
        )
        val smallImage = squareImage.scale(SAVED_SIDE_LENGTH, SAVED_SIDE_LENGTH)
        return write(imageEffect.applyTo(smallImage.toPixelImage()).toBitmap())
    }

    override fun load(fileName: String): Bitmap? = BitmapFactory.decodeFile(fileFor(fileName).path)

    override fun readBytes(fileName: String): ByteArray? = fileFor(fileName).takeIf { it.isFile }?.readBytes()

    override fun writeBytes(bytes: ByteArray): String? {
        val image = decodeSmallEnough { bytes.inputStream() } ?: return null
        return write(image)
    }

    override fun deleteAll() {
        folder.deleteRecursively()
    }

    private fun decodeSmallEnough(readImage: () -> InputStream?): Bitmap? {
        val imageBounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        readImage()?.use { BitmapFactory.decodeStream(it, null, imageBounds) }
        val shortestSide = minOf(imageBounds.outWidth, imageBounds.outHeight)
        if (shortestSide <= 0) return null

        val decodingOptions = BitmapFactory.Options().apply {
            inSampleSize = (shortestSide / (SAVED_SIDE_LENGTH * 2)).coerceAtLeast(1)
        }
        return readImage()?.use { BitmapFactory.decodeStream(it, null, decodingOptions) }
    }

    private fun write(image: Bitmap): String {
        folder.mkdirs()
        val fileName = "${UUID.randomUUID()}.png"
        fileFor(fileName).outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return fileName
    }

    private fun fileFor(fileName: String) = File(folder, File(fileName).name)
}
