package mg.giga.launcher.home

import mg.giga.launcher.apps.AppId
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.items.Item
import mg.giga.launcher.items.ItemPicture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemDescriptionTest {
    private val maps = Item(AppId("maps"), "Maps", ItemPicture.AppIcon(AppId("maps")), description = "Finds the way.")
    private val carryingMaps = HomeUiState(
        items = listOf(maps),
        inventory = Inventory().pickUp(maps.id),
        isInventoryLoaded = true,
    )

    @Test
    fun `selected item is named and described`() {
        assertEquals(ItemDescription("Maps", "Finds the way."), describeHomeState(carryingMaps.copy(selectedSlotIndex = 0)))
    }

    @Test
    fun `moving an item asks for a slot`() {
        val movingMaps = carryingMaps.copy(selectedSlotIndex = 0, slotMode = SlotMode.Moving)

        assertEquals("Tap a slot for Maps.", describeHomeState(movingMaps).title)
    }

    @Test
    fun `an uninstalled item is called missing`() {
        val withoutApps = carryingMaps.copy(items = emptyList(), selectedSlotIndex = 0)

        assertEquals(MISSING_ITEM_NAME, describeHomeState(withoutApps).title)
    }

    @Test
    fun `dropping the only item talks about the drop first`() {
        val afterDrop = carryingMaps.copy(inventory = carryingMaps.inventory.drop(slotIndex = 0))

        assertEquals("You dropped Maps.", describeHomeState(afterDrop).title)
        assertTrue(afterDrop.canUndoDrop)
        assertFalse(afterDrop.copy(selectedSlotIndex = 1).canUndoDrop)
    }

    @Test
    fun `an empty inventory points to storage once it is loaded`() {
        assertEquals("Nothing here.", describeHomeState(HomeUiState(isInventoryLoaded = true)).title)
        assertEquals("Select an item.", describeHomeState(HomeUiState()).title)
    }

    @Test
    fun `a message is shown before anything else`() {
        assertEquals("Nothing happens.", describeHomeState(carryingMaps.copy(message = "Nothing happens.")).title)
    }
}
