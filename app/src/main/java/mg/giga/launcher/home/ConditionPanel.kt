package mg.giga.launcher.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import mg.giga.launcher.battery.BatteryCondition
import mg.giga.launcher.battery.createPulseLine
import mg.giga.launcher.ui.components.metalFrame
import mg.giga.launcher.ui.theme.LocalPalette
import mg.giga.launcher.ui.theme.color

@Composable
fun ConditionPanel(batteryPercentage: Int?, modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    Column(modifier.metalFrame().padding(10.dp)) {
        Text(text = "Condition", style = MaterialTheme.typography.titleMedium)
        if (batteryPercentage == null) {
            Text(text = "Unknown", color = palette.secondaryText)
        } else {
            val condition = BatteryCondition.fromPercentage(batteryPercentage)
            PulseGraph(
                heights = createPulseLine(condition),
                lineColor = condition.color,
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(palette.background),
            )
            Text(text = condition.name, color = condition.color, style = MaterialTheme.typography.titleMedium)
            Text(text = "Battery $batteryPercentage%")
        }
    }
}

@Composable
private fun PulseGraph(heights: List<Float>, lineColor: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val pointSpacing = size.width / (heights.size - 1)
        val middle = size.height / 2
        val highestOffset = size.height * 0.42f
        val pulsePath = Path()
        heights.forEachIndexed { pointIndex, height ->
            val horizontalPosition = pointIndex * pointSpacing
            val verticalPosition = middle - height * highestOffset
            if (pointIndex == 0) {
                pulsePath.moveTo(horizontalPosition, verticalPosition)
            } else {
                pulsePath.lineTo(horizontalPosition, verticalPosition)
            }
        }
        drawPath(pulsePath, lineColor, style = Stroke(width = 2.dp.toPx()))
    }
}
