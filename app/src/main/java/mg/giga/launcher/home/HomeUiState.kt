package mg.giga.launcher.home

import mg.giga.launcher.apps.AppId
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.items.Item
import mg.giga.launcher.items.findItem
import mg.giga.launcher.settings.LauncherSettings

enum class SlotMode { Selecting, Moving, Combining }

data class HomeUiState(
    val items: List<Item> = emptyList(),
    val inventory: Inventory = Inventory(),
    val isInventoryLoaded: Boolean = false,
    val settings: LauncherSettings = LauncherSettings(),
    val batteryPercentage: Int? = null,
    val selectedSlotIndex: Int? = null,
    val slotMode: SlotMode = SlotMode.Selecting,
    val lastOpenedItemId: AppId? = null,
    val message: String? = null,
    val messageCounts: Map<AppId, Int> = emptyMap(),
) {
    val selectedItemId: AppId?
        get() = selectedSlotIndex?.let { slotIndex -> inventory.slots.getOrNull(slotIndex) }

    val selectedItem: Item?
        get() = selectedItemId?.let { items.findItem(it) }

    val droppedItem: Item?
        get() = inventory.lastDroppedItem?.let { items.findItem(it.appId) }

    val lastOpenedItem: Item?
        get() = lastOpenedItemId?.let { items.findItem(it) }

    val canUndoDrop: Boolean
        get() = selectedSlotIndex == null && message == null && inventory.lastDroppedItem != null
}
