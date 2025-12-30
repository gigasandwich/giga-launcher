package mg.giga.launcher.storage

import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.navigation.LauncherScreen
import mg.giga.launcher.state.LauncherFixture
import org.junit.Assert.assertEquals
import org.junit.Test

class StorageKeeperTest {
    private val launcher = LauncherFixture()
    private val storageKeeper = StorageKeeper(launcher.inventory, launcher.navigator)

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
}
