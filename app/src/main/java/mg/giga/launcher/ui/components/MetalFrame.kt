package mg.giga.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import mg.giga.launcher.ui.theme.LocalPalette

@Composable
fun Modifier.metalFrame(): Modifier {
    val palette = LocalPalette.current
    val metalShine = Brush.linearGradient(listOf(palette.lightCase, palette.case, palette.darkCase))
    return this
        .background(Brush.verticalGradient(listOf(palette.panel, palette.darkPanel)))
        .border(3.dp, metalShine, RectangleShape)
}
