package mg.giga.launcher.editing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import mg.giga.launcher.ui.theme.LocalPalette
import mg.giga.launcher.ui.theme.Palette

@Composable
fun AddImagesButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
        modifier = modifier
            .background(palette.darkPanel)
            .drawBehind { drawFrameCorners(palette.lightCase) }
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Add your images" },
    ) {
        Canvas(Modifier.size(width = 38.dp, height = 30.dp)) { drawPhoto(palette) }
        Text(text = "Your images", style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
    }
}

private fun DrawScope.drawFrameCorners(color: Color) {
    val length = 14.dp.toPx()
    val thickness = 3.dp.toPx()
    for (left in listOf(0f, size.width - length)) {
        for (top in listOf(0f, size.height - thickness)) drawRect(color, Offset(left, top), Size(length, thickness))
    }
    for (left in listOf(0f, size.width - thickness)) {
        for (top in listOf(0f, size.height - length)) drawRect(color, Offset(left, top), Size(thickness, length))
    }
}

private fun DrawScope.drawPhoto(palette: Palette) {
    val border = 2.dp.toPx()
    val photo = Size(size.width * 0.86f, size.height * 0.86f)
    val hills = Path().apply {
        moveTo(border, photo.height - border)
        lineTo(photo.width * 0.32f, photo.height * 0.42f)
        lineTo(photo.width * 0.52f, photo.height * 0.68f)
        lineTo(photo.width * 0.68f, photo.height * 0.52f)
        lineTo(photo.width - border, photo.height - border)
        close()
    }
    drawRect(palette.text, size = photo)
    drawRect(palette.panel, Offset(border, border), Size(photo.width - border * 2, photo.height - border * 2))
    drawPath(hills, palette.lightCase)
    drawCircle(palette.text, radius = photo.height * 0.10f, center = Offset(photo.width * 0.72f, photo.height * 0.28f))
    drawPlusBadge(palette)
}

private fun DrawScope.drawPlusBadge(palette: Palette) {
    val side = 15.dp.toPx()
    val thickness = 3.dp.toPx()
    val inset = 3.dp.toPx()
    val corner = Offset(size.width - side, size.height - side)
    drawRect(palette.accent, corner, Size(side, side))
    drawRect(palette.text, corner + Offset(inset, (side - thickness) / 2), Size(side - inset * 2, thickness))
    drawRect(palette.text, corner + Offset((side - thickness) / 2, inset), Size(thickness, side - inset * 2))
}
