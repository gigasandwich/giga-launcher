package mg.giga.launcher.ui.theme

import androidx.compose.ui.graphics.Color
import mg.giga.launcher.settings.ColorChoice

fun ColorChoice.toPalette() = Palette(panel = Color(panel), case = Color(case), accent = Color(accent), text = Color(text))
