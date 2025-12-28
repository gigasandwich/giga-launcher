package mg.giga.launcher.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class BlockOrderTest {
    private val blocks = listOf(HomeBlock.Menu, HomeBlock.Items, HomeBlock.Status)

    @Test
    fun `a block moves one place`() {
        assertEquals(listOf(HomeBlock.Items, HomeBlock.Menu, HomeBlock.Status), blocks.movedBy(HomeBlock.Items, -1))
        assertEquals(listOf(HomeBlock.Menu, HomeBlock.Status, HomeBlock.Items), blocks.movedBy(HomeBlock.Items, 1))
    }

    @Test
    fun `the first and last blocks stay on the screen`() {
        assertEquals(blocks, blocks.movedBy(HomeBlock.Menu, -1))
        assertEquals(blocks, blocks.movedBy(HomeBlock.Status, 1))
    }
}
