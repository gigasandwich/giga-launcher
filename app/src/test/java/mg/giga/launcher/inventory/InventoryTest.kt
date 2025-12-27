package mg.giga.launcher.inventory

import mg.giga.launcher.apps.AppId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InventoryTest {
    private val phone = AppId("phone")
    private val messages = AppId("messages")
    private val camera = AppId("camera")
    private val music = AppId("music")
    private val sevenApps = List(7) { appNumber -> AppId("app $appNumber") }

    @Test
    fun `a new inventory has one empty page`() {
        assertEquals(listOf(List(6) { null }), Inventory().pages)
    }

    @Test
    fun `a picked up item goes to the first empty slot`() {
        val inventory = inventoryOf(listOf(phone, messages, camera)).drop(slotIndex = 1).pickUp(music)

        assertEquals(listOf(phone, music, camera), inventory.slots.take(3))
    }

    @Test
    fun `the same app is never carried twice`() {
        assertEquals(inventoryOf(listOf(phone)), inventoryOf(listOf(phone, phone)))
    }

    @Test
    fun `a seventh item starts a second page`() {
        val inventory = inventoryOf(sevenApps)

        assertEquals(2, inventory.pages.size)
        assertEquals(sevenApps.last(), inventory.pages[1].first())
    }

    @Test
    fun `an emptied last page is removed`() {
        val inventory = inventoryOf(sevenApps).drop(slotIndex = 6)

        assertEquals(1, inventory.pages.size)
    }

    @Test
    fun `undo puts the item back in its original slot`() {
        val inventory = inventoryOf(listOf(phone, messages, camera))

        assertEquals(inventory, inventory.drop(slotIndex = 1).undoDrop())
    }

    @Test
    fun `undo brings back a page that was removed`() {
        val inventory = inventoryOf(sevenApps)

        assertEquals(inventory, inventory.drop(slotIndex = 6).undoDrop())
    }

    @Test
    fun `undo keeps an item that took the original slot`() {
        val inventory = inventoryOf(listOf(phone, messages)).drop(slotIndex = 0).pickUp(camera).undoDrop()

        assertEquals(listOf(camera, messages, phone), inventory.slots.take(3))
    }

    @Test
    fun `undo works only once`() {
        val restoredInventory = inventoryOf(listOf(phone)).drop(slotIndex = 0).undoDrop()

        assertNull(restoredInventory.lastDroppedItem)
        assertEquals(restoredInventory, restoredInventory.undoDrop())
    }

    @Test
    fun `dropping an empty or missing slot changes nothing`() {
        val inventory = inventoryOf(listOf(phone))

        assertEquals(inventory, inventory.drop(slotIndex = 3))
        assertEquals(inventory, inventory.drop(slotIndex = 99))
    }

    @Test
    fun `two items can swap places`() {
        val inventory = inventoryOf(listOf(phone, messages)).swapSlots(0, 1)

        assertEquals(listOf(messages, phone), inventory.slots.take(2))
    }

    @Test
    fun `an item can move to an empty slot`() {
        val inventory = inventoryOf(listOf(phone)).swapSlots(0, 5)

        assertNull(inventory.slots[0])
        assertEquals(phone, inventory.slots[5])
    }

    @Test
    fun `swapping with a missing slot changes nothing`() {
        val inventory = inventoryOf(listOf(phone))

        assertEquals(inventory, inventory.swapSlots(0, 6))
        assertEquals(inventory, inventory.swapSlots(-1, 0))
    }

    private fun inventoryOf(appIds: List<AppId>): Inventory =
        appIds.fold(Inventory()) { inventory, appId -> inventory.pickUp(appId) }

    @Test
    fun `an app can be picked up into a chosen slot`() {
        val flashlight = AppId("flashlight")

        assertEquals(flashlight, Inventory().pickUp(flashlight, targetSlotIndex = 4).slots[4])
    }

    @Test
    fun `a slot that is taken is never overwritten`() {
        val radio = AppId("radio")
        val flashlight = AppId("flashlight")

        val inventory = Inventory().pickUp(radio).pickUp(flashlight, targetSlotIndex = 0)

        assertEquals(listOf(radio, flashlight), inventory.slots.take(2))
    }

    @Test
    fun `a removed app can't come back with undo`() {
        val radio = AppId("radio")
        val inventory = Inventory().pickUp(radio).drop(slotIndex = 0)

        assertEquals(Inventory(), inventory.remove(radio).undoDrop())
    }
}
