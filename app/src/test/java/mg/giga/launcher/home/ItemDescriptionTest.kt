package mg.giga.launcher.home

import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.InstalledApp
import mg.giga.launcher.inventory.Inventory
import org.junit.Assert.assertEquals
import org.junit.Test

class ItemDescriptionTest {
    private val maps = AppId("maps")
    private val carryingMaps = HomeUiState(
        installedApps = listOf(InstalledApp(maps, "Maps")),
        inventory = Inventory().pickUp(maps),
        isInventoryLoaded = true,
    )

    @Test
    fun `selected item is named`() {
        assertEquals("Maps", describeHomeState(carryingMaps.copy(selectedSlotIndex = 0)).title)
    }

    @Test
    fun `moving an item asks for a slot`() {
        val movingMaps = carryingMaps.copy(selectedSlotIndex = 0, isMovingItem = true)

        assertEquals("Tap the slot where it should go.", describeHomeState(movingMaps).details)
    }

    @Test
    fun `an uninstalled item is called missing`() {
        val withoutApps = carryingMaps.copy(installedApps = emptyList(), selectedSlotIndex = 0)

        assertEquals(MISSING_ITEM_NAME, describeHomeState(withoutApps).title)
    }

    @Test
    fun `dropping the only item talks about the drop first`() {
        val afterDrop = carryingMaps.copy(inventory = carryingMaps.inventory.drop(slotIndex = 0))

        assertEquals("Maps dropped", describeHomeState(afterDrop).title)
    }

    @Test
    fun `an empty inventory points to storage once it is loaded`() {
        assertEquals("Nothing here", describeHomeState(HomeUiState(isInventoryLoaded = true)).title)
        assertEquals("Inventory", describeHomeState(HomeUiState()).title)
    }

    @Test
    fun `last used app is shown when nothing else is going on`() {
        assertEquals("Last used.", describeHomeState(carryingMaps.copy(lastOpenedAppId = maps)).details)
    }
}
