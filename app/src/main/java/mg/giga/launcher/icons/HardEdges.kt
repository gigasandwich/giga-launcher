package mg.giga.launcher.icons

class HardEdges(private val highestTransparentAlpha: Int = 110) : IconEffect {
    override fun applyTo(image: PixelImage): PixelImage = image.mapPixels { argbColor, _, _ ->
        val isVisible = argbColor.alphaChannel > highestTransparentAlpha
        argbColorOf(
            alpha = if (isVisible) MAXIMUM_CHANNEL_VALUE else 0,
            red = argbColor.redChannel,
            green = argbColor.greenChannel,
            blue = argbColor.blueChannel,
        )
    }
}
