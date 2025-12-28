package mg.giga.launcher.settings

fun List<HomeBlock>.movedBy(block: HomeBlock, change: Int): List<HomeBlock> {
    val currentIndex = indexOf(block)
    if (currentIndex < 0) return this
    val newIndex = (currentIndex + change).coerceIn(indices)
    return toMutableList().apply { add(newIndex, removeAt(currentIndex)) }
}
