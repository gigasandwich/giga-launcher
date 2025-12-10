package mg.giga.launcher.icons

const val MAXIMUM_CHANNEL_VALUE = 255

val Int.alphaChannel: Int get() = this ushr 24
val Int.redChannel: Int get() = this shr 16 and 0xFF
val Int.greenChannel: Int get() = this shr 8 and 0xFF
val Int.blueChannel: Int get() = this and 0xFF

fun argbColorOf(alpha: Int, red: Int, green: Int, blue: Int): Int =
    (alpha shl 24) or (red shl 16) or (green shl 8) or blue

fun Int.mapColorChannels(transformChannel: (Int) -> Int): Int = argbColorOf(
    alpha = alphaChannel,
    red = transformChannel(redChannel),
    green = transformChannel(greenChannel),
    blue = transformChannel(blueChannel),
)
