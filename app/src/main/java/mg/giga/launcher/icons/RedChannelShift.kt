package mg.giga.launcher.icons

class RedChannelShift(private val shiftedColumns: Int = 1) : IconEffect {
    override fun applyTo(image: PixelImage): PixelImage = image.mapPixels { argbColor, column, row ->
        val sourceColumn = column - shiftedColumns
        val sourceColor = if (sourceColumn >= 0) image.colorAt(sourceColumn, row) else argbColor
        val isSourceVisible = sourceColor.alphaChannel == MAXIMUM_CHANNEL_VALUE

        argbColorOf(
            alpha = argbColor.alphaChannel,
            red = if (isSourceVisible) sourceColor.redChannel else argbColor.redChannel,
            green = argbColor.greenChannel,
            blue = argbColor.blueChannel,
        )
    }
}
