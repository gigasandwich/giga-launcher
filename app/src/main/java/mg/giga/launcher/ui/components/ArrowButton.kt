package mg.giga.launcher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import mg.giga.launcher.ui.theme.LocalPalette

private const val ARROW_STEP_COUNT = 5

enum class ArrowDirection { Left, Right }

@Composable
fun ArrowButton(
    direction: ArrowDirection,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
) {
    val palette = LocalPalette.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .alpha(if (isEnabled) 1f else 0.38f)
            .sizeIn(minWidth = 36.dp, minHeight = 36.dp)
            .raisedPanel(isHighlighted = false)
            .clickable(enabled = isEnabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
    ) {
        Canvas(Modifier.size(width = 13.dp, height = 22.dp)) {
            drawPixelArrow(direction, Color.Black, Color.Black, shift = Offset(2.dp.toPx(), 2.dp.toPx()))
            drawPixelArrow(direction, palette.lightCase, palette.case, shift = Offset.Zero)
        }
    }
}

private fun DrawScope.drawPixelArrow(direction: ArrowDirection, topColor: Color, bottomColor: Color, shift: Offset) {
    val stepWidth = size.width / ARROW_STEP_COUNT
    for (step in 0 until ARROW_STEP_COUNT) {
        val halfHeight = size.height / 2 * (step + 1) / ARROW_STEP_COUNT
        val column = if (direction == ArrowDirection.Left) step else ARROW_STEP_COUNT - 1 - step
        val columnSize = Size(stepWidth + 1, halfHeight)
        drawRect(topColor, Offset(column * stepWidth, center.y - halfHeight) + shift, columnSize)
        drawRect(bottomColor, Offset(column * stepWidth, center.y) + shift, columnSize)
    }
}
