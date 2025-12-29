package mg.giga.launcher.home

import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
import mg.giga.launcher.battery.heartbeatFor
import mg.giga.launcher.ui.theme.color
import mg.giga.launcher.ui.theme.mixWith

private const val NANOS_PER_MILLI = 1_000_000f

@Composable
fun HeartMonitor(batteryPercentage: Int, modifier: Modifier = Modifier) {
    val color = BatteryCondition.fromPercentage(batteryPercentage).color
    val heartbeat = remember(batteryPercentage) { heartbeatFor(batteryPercentage) }
    val scrolledShare by rememberScrolledShare(heartbeat.durationMillis)
    Canvas(modifier.clipToBounds()) {
        drawMonitorBackground(color)
        val heartbeatPath = createHeartbeatPath(heartbeat)
        translate(left = -scrolledShare * size.width) {
            drawPath(heartbeatPath, color, style = Stroke(2.dp.toPx(), join = StrokeJoin.Round))
        }
    }
}

// Normal compose animations stand still when battery saver turns animations off.
@Composable
private fun rememberScrolledShare(durationMillis: Int): State<Float> {
    val scrolledShare = remember { mutableFloatStateOf(0f) }
    val currentDurationMillis by rememberUpdatedState(durationMillis)
    LaunchedEffect(Unit) {
        var previousFrameNanos = withInfiniteAnimationFrameNanos { it }
        while (true) {
            withInfiniteAnimationFrameNanos { frameNanos ->
                val passedMillis = (frameNanos - previousFrameNanos) / NANOS_PER_MILLI
                scrolledShare.floatValue = (scrolledShare.floatValue + passedMillis / currentDurationMillis) % 1f
                previousFrameNanos = frameNanos
            }
        }
    }
    return scrolledShare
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
