package mg.giga.launcher.ui.theme

import androidx.compose.ui.graphics.Color

fun Color.mixWith(otherColor: Color, shareKept: Float): Color {
    fun mixChannel(ownChannel: Float, otherChannel: Float) =
        ownChannel * shareKept + otherChannel * (1 - shareKept)

    return Color(
        red = mixChannel(red, otherColor.red),
        green = mixChannel(green, otherColor.green),
        blue = mixChannel(blue, otherColor.blue),
    )
}
