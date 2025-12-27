package mg.giga.launcher.inspect

import android.graphics.Bitmap
import android.graphics.Canvas as BitmapCanvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.core.graphics.createBitmap

private const val LAYER_COUNT = 16
private const val THICKNESS = 0.14f
private const val KEYPAD_DISTANCE = 0.02f
private const val PICTURE_SHARE = 0.72f
private const val SIDE_SHADE = 0xFF8A8A8A.toInt()

@Composable
fun SolidPicture(picture: ImageBitmap, rotation: Rotation, hasKeypad: Boolean, modifier: Modifier = Modifier) {
    val pictureBitmap = remember(picture) { picture.asAndroidBitmap() }
    val keypadBitmap = remember { createKeypadBitmap() }
    val facePaint = remember { Paint().apply { isFilterBitmap = false } }
    val sidePaint = remember {
        Paint(facePaint).apply { colorFilter = PorterDuffColorFilter(SIDE_SHADE, PorterDuff.Mode.MULTIPLY) }
    }

    Canvas(modifier) {
        fun drawKeypad() = drawLayer(keypadBitmap, facePaint, rotation, depth = -THICKNESS / 2 - KEYPAD_DISTANCE)

        if (hasKeypad && rotation.isFrontCloser) drawKeypad()
        val layersFromBack = (0 until LAYER_COUNT).toList()
        val layersFromFarthest = if (rotation.isFrontCloser) layersFromBack else layersFromBack.reversed()
        layersFromFarthest.forEach { layerIndex ->
            val isOutside = layerIndex == layersFromFarthest.last()
            val depth = THICKNESS * (layerIndex.toFloat() / (LAYER_COUNT - 1) - 0.5f)
            drawLayer(pictureBitmap, if (isOutside) facePaint else sidePaint, rotation, depth)
        }
        if (hasKeypad && !rotation.isFrontCloser) drawKeypad()
    }
}

private fun DrawScope.drawLayer(bitmap: Bitmap, paint: Paint, rotation: Rotation, depth: Float) {
    val pictureSize = minOf(size.width, size.height) * PICTURE_SHARE
    val corners = listOf(-0.5f to -0.5f, 0.5f to -0.5f, 0.5f to 0.5f, -0.5f to 0.5f)
    val cornersOnScreen = corners.flatMap { (horizontal, vertical) ->
        val point = rotation.project(horizontal, vertical, depth)
        listOf(center.x + point.horizontalShare * pictureSize, center.y + point.verticalShare * pictureSize)
    }
    val bitmapWidth = bitmap.width.toFloat()
    val bitmapHeight = bitmap.height.toFloat()
    val cornersOnBitmap = floatArrayOf(0f, 0f, bitmapWidth, 0f, bitmapWidth, bitmapHeight, 0f, bitmapHeight)
    val bitmapToScreen = Matrix().apply {
        setPolyToPoly(cornersOnBitmap, 0, cornersOnScreen.toFloatArray(), 0, corners.size)
    }
    drawIntoCanvas { it.nativeCanvas.drawBitmap(bitmap, bitmapToScreen, paint) }
}

private fun createKeypadBitmap(): Bitmap {
    val keypad = createBitmap(64, 64)
    val canvas = BitmapCanvas(keypad)
    fun drawBox(left: Int, top: Int, width: Int, height: Int, color: Int) = canvas.drawRect(
        left.toFloat(), top.toFloat(), (left + width).toFloat(), (top + height).toFloat(), Paint().apply { this.color = color },
    )

    drawBox(left = 19, top = 15, width = 26, height = 34, color = 0xFF55525C.toInt())
    drawBox(left = 22, top = 18, width = 20, height = 7, color = 0xFF100404.toInt())
    drawBox(left = 37, top = 20, width = 3, height = 3, color = 0xFFFF2A1C.toInt())
    for (row in 0 until 4) {
        for (column in 0 until 3) {
            drawBox(left = 22 + column * 7, top = 28 + row * 5, width = 5, height = 3, color = 0xFFC9C6D0.toInt())
        }
    }
    return keypad
}
