package mg.giga.launcher.pictures

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RectF
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withRotation

private const val FOLDER_SIDE = 128f
private const val SHADOW_SHIFT = 3f
private const val LINE_SPACING = 11f
private val PAPER_COLOR = Color.rgb(222, 208, 166)
private val BACK_PAPER_COLOR = Color.rgb(176, 156, 108)
private val PAPER_EDGE_COLOR = Color.rgb(92, 74, 42)
private val PAPER_LINE_COLOR = Color.rgb(190, 172, 124)
private val CLIP_COLOR = Color.rgb(150, 154, 166)

private data class Placement(val centerX: Float, val centerY: Float, val side: Float, val degrees: Float)

private val PLACEMENTS_BY_COUNT = mapOf(
    1 to listOf(Placement(64f, 68f, 72f, -5f)),
    2 to listOf(Placement(46f, 50f, 64f, -9f), Placement(80f, 82f, 64f, 7f)),
    3 to listOf(Placement(42f, 46f, 56f, -10f), Placement(86f, 54f, 56f, 8f), Placement(62f, 90f, 56f, -3f)),
    4 to listOf(
        Placement(42f, 44f, 52f, -9f), Placement(86f, 48f, 52f, 7f),
        Placement(44f, 88f, 52f, 5f), Placement(86f, 90f, 52f, -7f),
    ),
)

fun paintPaperFolder(itemPictures: List<Bitmap>): Bitmap {
    val folder = createBitmap(FOLDER_SIDE.toInt(), FOLDER_SIDE.toInt())
    val canvas = Canvas(folder)
    canvas.drawSheet(BACK_PAPER_COLOR, degrees = 7f)
    canvas.drawSheet(PAPER_COLOR, degrees = -3f)
    val placements = PLACEMENTS_BY_COUNT[itemPictures.size].orEmpty()
    itemPictures.zip(placements).forEach { (picture, placement) -> canvas.drawItem(picture, placement) }
    canvas.drawPaperClip()
    return folder
}

private fun Canvas.drawSheet(color: Int, degrees: Float) = withRotation(degrees, FOLDER_SIDE / 2, FOLDER_SIDE / 2) {
    val sheet = RectF(13f, 9f, 115f, 119f)
    val paint = Paint().apply { this.color = color }
    drawRect(sheet, paint)
    paint.color = PAPER_LINE_COLOR
    generateSequence(sheet.top + LINE_SPACING) { it + LINE_SPACING }.takeWhile { it < sheet.bottom }.forEach { line ->
        drawLine(sheet.left + 8, line, sheet.right - 8, line, paint)
    }
    paint.color = PAPER_EDGE_COLOR
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 2f
    drawRect(sheet, paint)
}

private fun Canvas.drawItem(picture: Bitmap, placement: Placement) =
    withRotation(placement.degrees, placement.centerX, placement.centerY) {
        val halfSide = placement.side / 2
        val place = RectF(
            placement.centerX - halfSide, placement.centerY - halfSide,
            placement.centerX + halfSide, placement.centerY + halfSide,
        )
        val shadowPaint = Paint().apply {
            colorFilter = PorterDuffColorFilter(Color.BLACK, PorterDuff.Mode.SRC_IN)
            alpha = 120
        }
        val shadowPlace = RectF(place).apply { offset(SHADOW_SHIFT, SHADOW_SHIFT) }
        drawBitmap(picture, null, shadowPlace, shadowPaint)
        drawBitmap(picture, null, place, null)
    }

private fun Canvas.drawPaperClip() {
    val paint = Paint().apply {
        color = CLIP_COLOR
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    drawRect(RectF(60f, 2f, 74f, 30f), paint)
    drawRect(RectF(64f, 8f, 70f, 24f), paint)
}
