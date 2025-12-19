package mg.giga.launcher.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import mg.giga.launcher.battery.BatteryCondition
import mg.giga.launcher.battery.Heartbeat
import mg.giga.launcher.battery.heartbeat
import mg.giga.launcher.ui.theme.color
import mg.giga.launcher.ui.theme.mixWith

@Composable
fun HeartMonitor(condition: BatteryCondition, modifier: Modifier = Modifier) = key(condition) {
    val scrolledShare by rememberInfiniteTransition(label = "heartbeat").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(condition.heartbeat.durationMillis, easing = LinearEasing)),
        label = "scrolled share",
    )
    Canvas(modifier.clipToBounds()) {
        drawMonitorBackground(condition.color)
        val heartbeatPath = createHeartbeatPath(condition.heartbeat)
        translate(left = -scrolledShare * size.width) {
            drawPath(heartbeatPath, condition.color, style = Stroke(2.dp.toPx(), join = StrokeJoin.Round))
        }
    }
}

private fun DrawScope.drawMonitorBackground(lineColor: Color) {
    drawRect(lineColor.mixWith(Color.Black, shareKept = 0.09f))
    val rowSpacing = 7.dp.toPx()
    generateSequence(rowSpacing) { it + rowSpacing }.takeWhile { it < size.height }.forEach { rowPosition ->
        drawLine(
            color = lineColor.copy(alpha = 0.18f),
            start = Offset(0f, rowPosition),
            end = Offset(size.width, rowPosition),
            strokeWidth = 1.dp.toPx(),
        )
    }
}

private fun DrawScope.createHeartbeatPath(heartbeat: Heartbeat) = Path().apply {
    val firstPoint = heartbeat.points.first()
    moveTo(0f, firstPoint.verticalShare * size.height)
    for (repetition in 0..1) {
        heartbeat.points.forEach { point ->
            lineTo((repetition + point.horizontalShare) * size.width, point.verticalShare * size.height)
        }
    }
}
