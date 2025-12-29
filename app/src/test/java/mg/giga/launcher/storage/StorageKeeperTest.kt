package mg.giga.launcher.storage

import mg.giga.launcher.combos.ItemPair
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.navigation.LauncherScreen
import mg.giga.launcher.state.LauncherFixture
import org.junit.Assert.assertEquals
import org.junit.Test

class StorageKeeperTest {
    private val launcher = LauncherFixture()
    private val storageKeeper = StorageKeeper(launcher.inventory, launcher.settings, launcher.itemCatalog, launcher.navigator)

    @Test
    fun `an app picked up for a slot lands there and closes storage`() {
        launcher.navigator.open(LauncherScreen.Storage(targetSlotIndex = 3))

        storageKeeper.pickUp(launcher.maps, targetSlotIndex = 3)

        assertEquals(launcher.maps, launcher.savedInventory?.slots?.get(3))
        assertEquals(LauncherScreen.Home, launcher.navigator.openScreens.value.last())
    }

    @Test
    fun `storage stays open when no slot was asked`() {
        launcher.navigator.open(LauncherScreen.Storage())

        storageKeeper.pickUp(launcher.maps, targetSlotIndex = null)

        assertEquals(Inventory().pickUp(launcher.maps), launcher.savedInventory)
        assertEquals(LauncherScreen.Storage(), launcher.navigator.openScreens.value.last())
    }

    @Test
    fun `a dropped app goes back to storage`() {
        storageKeeper.pickUp(launcher.maps, targetSlotIndex = null)

        storageKeeper.drop(launcher.maps)

        assertEquals(Inventory(), launcher.savedInventory)
    }

    @Test
    fun `a pair is saved once`() {
        val pair = ItemPair(launcher.phone, launcher.camera)
        val swappedPair = ItemPair(launcher.camera, launcher.phone)

        assertEquals("Saved. Carry both items to use it.", storageKeeper.saveCombo(pair, listOf(launcher.maps)))
        assertEquals("That pair is already used.", storageKeeper.saveCombo(swappedPair, listOf(launcher.maps)))
        assertEquals(1, launcher.settings.value.value?.combos?.size)
    }

    @Test
    fun `an item can't be combined with itself`() {
        val pair = ItemPair(launcher.phone, launcher.phone)

        assertEquals("Pick two different items.", storageKeeper.saveCombo(pair, listOf(launcher.maps)))
    }
}
