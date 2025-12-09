package mg.giga.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp

val LocalPalette = staticCompositionLocalOf { Palette.DrownedArchive }

private val LauncherTypography = Typography(
    bodyLarge = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 15.sp, lineHeight = 20.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.Serif, fontSize = 18.sp, lineHeight = 22.sp),
)

@Composable
fun GigalauncherTheme(
    palette: Palette = Palette.DrownedArchive,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalPalette provides palette) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = palette.accent,
                onPrimary = palette.text,
                background = palette.background,
                onBackground = palette.text,
                surface = palette.darkPanel,
                onSurface = palette.text,
            ),
            typography = LauncherTypography,
            content = content,
        )
    }
}
