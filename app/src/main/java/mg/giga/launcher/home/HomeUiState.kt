package mg.giga.launcher.home

import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.InstalledApp
import mg.giga.launcher.inventory.Inventory

data class HomeUiState(
    val installedApps: List<InstalledApp> = emptyList(),
    val inventory: Inventory = Inventory(),
    val isInventoryLoaded: Boolean = false,
    val batteryPercentage: Int? = null,
    val selectedSlotIndex: Int? = null,
    val isMovingItem: Boolean = false,
    val lastOpenedAppId: AppId? = null,
    val unavailableAppId: AppId? = null,
) {
    val selectedAppId: AppId?
        get() = selectedSlotIndex?.let { slotIndex -> inventory.slots.getOrNull(slotIndex) }

    val pictureAppId: AppId?
        get() = selectedAppId ?: inventory.lastDroppedItem?.appId

    fun findAppName(appId: AppId): String? = installedApps.firstOrNull { it.id == appId }?.name
}
