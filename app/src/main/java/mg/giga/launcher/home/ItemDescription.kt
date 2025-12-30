package mg.giga.launcher.home

const val MISSING_ITEM_NAME = "Missing item"

data class ItemDescription(val title: String, val details: String = "")

fun describeHomeState(uiState: HomeUiState): ItemDescription {
    val message = uiState.message
    return when {
        message != null -> ItemDescription(title = message)
        uiState.selectedItemId != null -> describeSelectedItem(uiState)
        uiState.inventory.lastDroppedItem != null ->
            ItemDescription(title = "You dropped ${uiState.droppedItem?.name ?: MISSING_ITEM_NAME}.")
        uiState.isInventoryLoaded && uiState.inventory.slots.all { it == null } ->
            ItemDescription(title = "Nothing here.", details = "Open Storage to carry an app.")
        else -> ItemDescription(title = "Select an item.")
    }
}

private fun describeSelectedItem(uiState: HomeUiState): ItemDescription {
    val item = uiState.selectedItem
        ?: return ItemDescription(MISSING_ITEM_NAME, "It may have been uninstalled. You can drop it.")
    return when (uiState.slotMode) {
        SlotMode.Selecting -> ItemDescription(item.name, item.description)
        SlotMode.Moving -> ItemDescription("Tap a slot for ${item.name}.", "You can also hold and drag items.")
        SlotMode.Combining ->
            ItemDescription("Combine ${item.name} with what?", "They go in a folder together.")
    }
}
