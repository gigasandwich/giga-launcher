package mg.giga.launcher.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import mg.giga.launcher.R

private val CarvedFont = FontFamily(Font(R.font.germania_one))
private val TypewriterFont = FontFamily(Font(R.font.courier_prime_bold, FontWeight.Bold))
private val EngravedShadow = Shadow(color = Color.Black, offset = Offset(2f, 3f), blurRadius = 1f)

private fun carvedText(size: Int) =
    TextStyle(fontFamily = CarvedFont, fontSize = size.sp, lineHeight = (size * 1.1f).sp, shadow = EngravedShadow)

private fun typewriterText(size: Int) = TextStyle(
    fontFamily = TypewriterFont,
    fontWeight = FontWeight.Bold,
    fontSize = size.sp,
    lineHeight = (size * 1.3f).sp,
)

val LauncherTypography = Typography(
    displayLarge = carvedText(56),
    headlineLarge = carvedText(32),
    titleLarge = carvedText(22),
    titleMedium = carvedText(19),
    titleSmall = carvedText(16),
    bodyLarge = typewriterText(16),
    bodyMedium = typewriterText(14),
    bodySmall = typewriterText(13),
)
