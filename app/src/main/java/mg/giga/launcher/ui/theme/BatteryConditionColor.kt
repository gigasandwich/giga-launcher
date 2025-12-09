package mg.giga.launcher.ui.theme

import androidx.compose.ui.graphics.Color
import mg.giga.launcher.battery.BatteryCondition

val BatteryCondition.color: Color
    get() = when (this) {
        BatteryCondition.Steady -> Color(0xFF35E04A)
        BatteryCondition.Wounded -> Color(0xFFE8C43C)
        BatteryCondition.Critical -> Color(0xFFFF4A3D)
    }
