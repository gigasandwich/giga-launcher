package mg.giga.launcher.icons

fun interface IconEffect {
    fun applyTo(image: PixelImage): PixelImage
}

class CombinedIconEffect(private val effects: List<IconEffect>) : IconEffect {
    override fun applyTo(image: PixelImage): PixelImage =
        effects.fold(image) { currentImage, effect -> effect.applyTo(currentImage) }
}

val OldTelevisionEffect: IconEffect = CombinedIconEffect(
    listOf(HardEdges(), LimitedColors(), RedChannelShift(), Scanlines()),
)
