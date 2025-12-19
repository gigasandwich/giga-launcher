package mg.giga.launcher.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import mg.giga.launcher.ui.theme.LocalPalette
import mg.giga.launcher.ui.theme.Palette

private val CaseShape = CutCornerShape(9.dp)
private val BEVEL_WIDTH = 2.dp

@Composable
fun Modifier.brassCase(): Modifier {
    val palette = LocalPalette.current
    return clip(CaseShape)
        .drawBehind {
            drawRect(
                Brush.verticalGradient(0f to palette.lightCase, 0.25f to palette.case, 1f to palette.darkCase),
            )
            drawRect(WornMetalBrush)
            drawOutline(
                CaseShape.createOutline(size, layoutDirection, this),
                palette.deepCase,
                style = Stroke(BEVEL_WIDTH.toPx()),
            )
            val cornerLength = 9.dp.toPx()
            drawLine(
                color = palette.lightCase,
                start = Offset(cornerLength, BEVEL_WIDTH.toPx()),
                end = Offset(size.width - cornerLength, BEVEL_WIDTH.toPx()),
                strokeWidth = BEVEL_WIDTH.toPx(),
            )
        }
        .padding(start = 7.dp, top = 6.dp, end = 7.dp, bottom = 7.dp)
}

@Composable
fun Modifier.sunkenScreen(): Modifier {
    val palette = LocalPalette.current
    return drawBehind {
        drawPanelGlow(palette)
        drawRect(horizontalStripes(lineColor = Color.White.copy(alpha = 0.03f), spacing = 6.dp, lineShare = 0.17f))
        drawBevel(topLeftColor = palette.deepCase, bottomRightColor = palette.lightCase)
    }.padding(BEVEL_WIDTH)
}

@Composable
fun Modifier.raisedPanel(isHighlighted: Boolean): Modifier {
    val palette = LocalPalette.current
    val topColor = if (isHighlighted) palette.accent else palette.panel
    val bottomColor = if (isHighlighted) palette.darkAccent else palette.darkPanel
    return drawBehind {
        drawRect(Brush.verticalGradient(listOf(topColor, bottomColor)))
        drawBevel(
            topLeftColor = if (isHighlighted) palette.lightAccent else palette.lightPanel,
            bottomRightColor = palette.background,
        )
    }
}

fun Modifier.televisionScanlines(): Modifier = drawWithContent {
    drawContent()
    drawRect(horizontalStripes(lineColor = Color.Black.copy(alpha = 0.17f), spacing = 3.dp, lineShare = 0.34f))
}

private fun DrawScope.drawPanelGlow(palette: Palette) = drawRect(
    Brush.radialGradient(
        colors = listOf(palette.panel, palette.darkPanel),
        center = Offset(size.width / 2, size.height * 0.2f),
        radius = maxOf(size.width, size.height, 1f) * 0.8f,
    ),
)

private fun DrawScope.horizontalStripes(lineColor: Color, spacing: Dp, lineShare: Float) = Brush.linearGradient(
    0f to Color.Transparent,
    1 - lineShare to Color.Transparent,
    1 - lineShare to lineColor,
    1f to lineColor,
    start = Offset.Zero,
    end = Offset(0f, spacing.toPx()),
    tileMode = TileMode.Repeated,
)

private fun DrawScope.drawBevel(topLeftColor: Color, bottomRightColor: Color) {
    val bevelWidth = BEVEL_WIDTH.toPx()
    val horizontalEdge = Size(size.width, bevelWidth)
    val verticalEdge = Size(bevelWidth, size.height)
    drawRect(bottomRightColor, Offset(0f, size.height - bevelWidth), horizontalEdge)
    drawRect(bottomRightColor, Offset(size.width - bevelWidth, 0f), verticalEdge)
    drawRect(topLeftColor, Offset.Zero, horizontalEdge)
    drawRect(topLeftColor, Offset.Zero, verticalEdge)
}
