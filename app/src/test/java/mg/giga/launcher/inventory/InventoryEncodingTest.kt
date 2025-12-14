package mg.giga.launcher.inventory

import mg.giga.launcher.apps.AppId
import org.junit.Assert.assertEquals
import org.junit.Test

class InventoryEncodingTest {
    @Test
    fun `empty slots keep their place`() {
        val inventory = Inventory(listOf(null, AppId("phone"), null, null, AppId("camera"), null))

        assertEquals(inventory, decodeInventory(encodeInventory(inventory)))
    }

    @Test
    fun `an empty inventory stays empty`() {
        assertEquals(Inventory(), decodeInventory(encodeInventory(Inventory())))
    }

    @Test
    fun `damaged data still gives full pages`() {
        assertEquals(6, decodeInventory("phone\ncamera").slots.size)
        assertEquals(Inventory(), decodeInventory(""))
    }
}
