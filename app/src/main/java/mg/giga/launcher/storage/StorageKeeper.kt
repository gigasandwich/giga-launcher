package mg.giga.launcher.storage

import mg.giga.launcher.apps.AppId
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.navigation.ScreenNavigator
import mg.giga.launcher.state.SavedState

class StorageKeeper(
    private val inventory: SavedState<Inventory>,
    private val navigator: ScreenNavigator,
) {
    fun pickUp(itemId: AppId, targetSlotIndex: Int?) {
        inventory.change { currentInventory ->
            if (targetSlotIndex == null) currentInventory.pickUp(itemId) else currentInventory.pickUp(itemId, targetSlotIndex)
        }
        if (targetSlotIndex != null) navigator.goHome()
    }

    fun drop(itemId: AppId) = inventory.change { it.remove(itemId) }
}
