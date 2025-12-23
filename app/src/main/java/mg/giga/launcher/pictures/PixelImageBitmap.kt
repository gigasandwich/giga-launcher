package mg.giga.launcher.pictures

import android.graphics.Bitmap
import androidx.core.graphics.createBitmap
import mg.giga.launcher.icons.PixelImage

fun Bitmap.toPixelImage(): PixelImage {
    val argbColors = IntArray(width * height)
    getPixels(argbColors, 0, width, 0, 0, width, height)
    return PixelImage(argbColors, sideLength = width)
}

fun PixelImage.toBitmap(): Bitmap = createBitmap(sideLength, sideLength).also { bitmap ->
    bitmap.setPixels(argbColors, 0, sideLength, 0, 0, sideLength, sideLength)
}
