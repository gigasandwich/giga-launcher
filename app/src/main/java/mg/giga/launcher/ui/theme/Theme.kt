package mg.giga.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalPalette = staticCompositionLocalOf { Palette.DrownedArchive }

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
