package mg.giga.launcher.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mg.giga.launcher.battery.BatteryCondition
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
            HeartMonitor(
                condition = condition,
                modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth().height(56.dp),
            )
            Text(text = condition.name, color = condition.color, style = MaterialTheme.typography.titleMedium)
            Text(text = "Battery $batteryPercentage%")
        }
    }
}
