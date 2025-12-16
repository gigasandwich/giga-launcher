package mg.giga.launcher.home

const val MISSING_ITEM_NAME = "Missing item"

data class ItemDescription(val title: String, val details: String)

fun describeHomeState(uiState: HomeUiState): ItemDescription {
    val selectedAppId = uiState.selectedAppId
    val droppedItem = uiState.inventory.lastDroppedItem
    val lastOpenedAppName = uiState.lastOpenedAppId?.let { uiState.findAppName(it) }
    return when {
        selectedAppId != null -> describeSelectedItem(uiState, uiState.findAppName(selectedAppId))
        droppedItem != null -> ItemDescription(
            title = "${uiState.findAppName(droppedItem.appId) ?: MISSING_ITEM_NAME} dropped",
            details = "The app is still installed.",
        )
        uiState.isInventoryLoaded && uiState.inventory.slots.all { it == null } -> ItemDescription(
            title = "Nothing here",
            details = "Open Storage to pick up an app.",
        )
        lastOpenedAppName != null -> ItemDescription(title = lastOpenedAppName, details = "Last used.")
        else -> ItemDescription(title = "Inventory", details = "Tap an item to see what it can do.")
    }
}

private fun describeSelectedItem(uiState: HomeUiState, appName: String?): ItemDescription = when {
    appName == null || uiState.unavailableAppId == uiState.selectedAppId -> ItemDescription(
        title = appName ?: MISSING_ITEM_NAME,
        details = "This app can't be opened. It may have been uninstalled.",
    )
    uiState.isMovingItem -> ItemDescription(title = appName, details = "Tap the slot where it should go.")
    else -> ItemDescription(title = appName, details = "What will you do with it?")
}
