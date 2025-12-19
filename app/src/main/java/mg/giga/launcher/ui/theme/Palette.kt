package mg.giga.launcher.ui.theme

import androidx.compose.ui.graphics.Color

data class Palette(
    val panel: Color,
    val case: Color,
    val accent: Color,
    val text: Color,
) {
    val background = panel.mixWith(Color.Black, shareKept = 0.13f)
    val darkPanel = panel.mixWith(Color.Black, shareKept = 0.42f)
    val lightPanel = panel.mixWith(Color.White, shareKept = 0.62f)
    val brightPanel = panel.mixWith(Color.White, shareKept = 0.80f)
    val lightCase = case.mixWith(Color.White, shareKept = 0.68f)
    val darkCase = case.mixWith(Color.Black, shareKept = 0.48f)
    val deepCase = case.mixWith(Color.Black, shareKept = 0.14f)
    val darkAccent = accent.mixWith(Color.Black, shareKept = 0.50f)
    val lightAccent = accent.mixWith(Color.White, shareKept = 0.55f)
    val secondaryText = text.mixWith(Color.Black, shareKept = 0.70f)

    companion object {
        val DrownedArchive = Palette(
            panel = Color(0xFF17594F),
            case = Color(0xFFA5834A),
            accent = Color(0xFFC4281F),
            text = Color(0xFFEFE6CF),
        )
    }
}
