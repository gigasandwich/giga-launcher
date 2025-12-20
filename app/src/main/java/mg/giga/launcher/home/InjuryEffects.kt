package mg.giga.launcher.home

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import mg.giga.launcher.battery.BatteryCondition

private val WOUND_COLOR = Color(0xFFC9100C)

private val PaleSkin = ColorFilter.colorMatrix(
    ColorMatrix(
        floatArrayOf(
            0.80f, 0.42f, 0.10f, 0f, 0f,
            0.19f, 0.86f, 0.09f, 0f, 0f,
            0.15f, 0.29f, 0.52f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f,
        ),
    ),
)

private val BloodyLight = ColorFilter.colorMatrix(
    ColorMatrix(
        floatArrayOf(
            0.60f, 0.60f, 0.20f, 0f, 0f,
            0.10f, 0.14f, 0.04f, 0f, 0f,
            0.10f, 0.12f, 0.04f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f,
        ),
    ),
)

fun portraitFilterFor(condition: BatteryCondition): ColorFilter? = when (condition) {
    BatteryCondition.Steady -> null
    BatteryCondition.Wounded -> PaleSkin
    BatteryCondition.Critical -> BloodyLight
}

fun Modifier.criticalGlow(isCritical: Boolean): Modifier = if (!isCritical) this else drawWithContent {
    drawContent()
    val glowDepth = size.width * 0.08f
    val edgeColors = listOf(WOUND_COLOR.copy(alpha = 0.45f), Color.Transparent)
    drawRect(Brush.verticalGradient(edgeColors, startY = 0f, endY = glowDepth))
    drawRect(Brush.verticalGradient(edgeColors, startY = size.height, endY = size.height - glowDepth))
    drawRect(Brush.linearGradient(edgeColors, start = Offset.Zero, end = Offset(glowDepth, 0f)))
    drawRect(Brush.linearGradient(edgeColors, start = Offset(size.width, 0f), end = Offset(size.width - glowDepth, 0f)))
}
