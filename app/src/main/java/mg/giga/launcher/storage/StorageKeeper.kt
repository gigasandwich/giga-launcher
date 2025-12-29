package mg.giga.launcher.storage

import mg.giga.launcher.apps.AppId
import mg.giga.launcher.combos.Combo
import mg.giga.launcher.combos.ComboRules
import mg.giga.launcher.combos.ItemPair
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.navigation.ScreenNavigator
import mg.giga.launcher.settings.LauncherSettings
import mg.giga.launcher.state.ItemCatalog
import mg.giga.launcher.state.SavedState

class StorageKeeper(
    private val inventory: SavedState<Inventory>,
    private val settings: SavedState<LauncherSettings>,
    private val itemCatalog: ItemCatalog,
    private val navigator: ScreenNavigator,
) {
    fun pickUp(itemId: AppId, targetSlotIndex: Int?) {
        inventory.change { currentInventory ->
            if (targetSlotIndex == null) currentInventory.pickUp(itemId) else currentInventory.pickUp(itemId, targetSlotIndex)
        }
        if (targetSlotIndex != null) navigator.goHome()
    }

    fun drop(itemId: AppId) = inventory.change { it.remove(itemId) }

    fun saveCombo(pair: ItemPair, openedItemIds: List<AppId>): String {
        val comboRules = ComboRules(itemCatalog.items.value, settings.value.value?.combos.orEmpty())
        return when {
            pair.firstItemId == pair.secondItemId -> "Pick two different items."
            comboRules.isPairTaken(pair) -> "That pair is already used."
            else -> {
                val combo = Combo(pair.firstItemId, pair.secondItemId, openedItemIds.distinct())
                settings.change { it.copy(combos = it.combos + combo) }
                "Saved. Carry both items to use it."
            }
        }
    }

    fun deleteCombo(combo: Combo) = settings.change { it.copy(combos = it.combos - combo) }
}
