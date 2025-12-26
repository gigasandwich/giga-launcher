package mg.giga.launcher.inventory

data class SlotGrid(val width: Float, val height: Float, val slotsPerRow: Int) {
    private val rowCount = SLOTS_PER_PAGE / slotsPerRow

    fun findSlotAt(horizontalPosition: Float, verticalPosition: Float): Int? {
        val isInsideGrid = horizontalPosition >= 0 && horizontalPosition < width &&
            verticalPosition >= 0 && verticalPosition < height
        if (!isInsideGrid) return null
        val column = (horizontalPosition / width * slotsPerRow).toInt()
        val row = (verticalPosition / height * rowCount).toInt()
        return row * slotsPerRow + column
    }
}
