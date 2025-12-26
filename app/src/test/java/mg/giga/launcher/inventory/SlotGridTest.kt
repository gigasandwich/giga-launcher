package mg.giga.launcher.inventory

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SlotGridTest {
    private val grid = SlotGrid(width = 200f, height = 300f, slotsPerRow = 2)

    @Test
    fun `positions are matched to slots row by row`() {
        assertEquals(0, grid.findSlotAt(10f, 10f))
        assertEquals(1, grid.findSlotAt(150f, 10f))
        assertEquals(2, grid.findSlotAt(10f, 150f))
        assertEquals(5, grid.findSlotAt(199f, 299f))
    }

    @Test
    fun `three slots per row make two rows`() {
        val wideGrid = grid.copy(slotsPerRow = 3)

        assertEquals(2, wideGrid.findSlotAt(190f, 10f))
        assertEquals(3, wideGrid.findSlotAt(10f, 290f))
    }

    @Test
    fun `outside the grid there is no slot`() {
        assertNull(grid.findSlotAt(-1f, 10f))
        assertNull(grid.findSlotAt(10f, 300f))
    }
}
