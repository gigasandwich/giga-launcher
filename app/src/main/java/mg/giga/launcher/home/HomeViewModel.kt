package mg.giga.launcher.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mg.giga.launcher.apps.AppCatalog
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.AppOpener
import mg.giga.launcher.apps.InstalledApp
import mg.giga.launcher.apps.StarterAppFinder
import mg.giga.launcher.battery.BatteryMonitor
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.inventory.InventoryRepository

class HomeViewModel(
    private val appCatalog: AppCatalog,
    private val starterAppFinder: StarterAppFinder,
    private val appOpener: AppOpener,
    private val inventoryRepository: InventoryRepository,
    private val batteryMonitor: BatteryMonitor,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = mutableUiState.asStateFlow()
    private var batteryJob: Job? = null

    init {
        viewModelScope.launch { loadInventory() }
    }

    fun onScreenShown() {
        refreshInstalledApps()
        batteryJob?.cancel()
        batteryJob = viewModelScope.launch { followBattery() }
    }

    fun onScreenHidden() {
        batteryJob?.cancel()
    }

    private fun refreshInstalledApps() {
        viewModelScope.launch {
            val installedApps = findInstalledApps()
            mutableUiState.update { it.copy(installedApps = installedApps) }
        }
    }

    fun tapSlot(slotIndex: Int) {
        val currentState = uiState.value
        val movedSlotIndex = currentState.selectedSlotIndex.takeIf { currentState.isMovingItem }
        when {
            movedSlotIndex != null -> moveItem(movedSlotIndex, slotIndex)
            currentState.inventory.slots.getOrNull(slotIndex) == null -> clearSelection()
            currentState.selectedSlotIndex == slotIndex -> clearSelection()
            else -> mutableUiState.update {
                it.copy(selectedSlotIndex = slotIndex, unavailableAppId = null)
            }
        }
    }

    fun clearSelection() {
        mutableUiState.update {
            it.copy(selectedSlotIndex = null, isMovingItem = false, unavailableAppId = null)
        }
    }

    fun equipSelectedItem() {
        val appId = uiState.value.selectedAppId ?: return
        val wasOpened = appOpener.open(appId)
        mutableUiState.update {
            if (wasOpened) {
                it.copy(lastOpenedAppId = appId, selectedSlotIndex = null, isMovingItem = false)
            } else {
                it.copy(unavailableAppId = appId)
            }
        }
    }

    fun startMovingSelectedItem() {
        mutableUiState.update { it.copy(isMovingItem = it.selectedAppId != null) }
    }

    fun dropSelectedItem() {
        val slotIndex = uiState.value.selectedSlotIndex ?: return
        changeInventory { inventory -> inventory.drop(slotIndex) }
    }

    fun undoDrop() = changeInventory { inventory -> inventory.undoDrop() }

    fun pickUp(appId: AppId) = changeInventory { inventory -> inventory.pickUp(appId) }

    private fun moveItem(fromSlotIndex: Int, toSlotIndex: Int) =
        changeInventory { inventory -> inventory.swapSlots(fromSlotIndex, toSlotIndex) }

    private fun changeInventory(change: (Inventory) -> Inventory) {
        if (!uiState.value.isInventoryLoaded) return
        val changedInventory = change(uiState.value.inventory)
        clearSelection()
        mutableUiState.update { it.copy(inventory = changedInventory) }
        viewModelScope.launch { inventoryRepository.save(changedInventory) }
    }

    private suspend fun loadInventory() {
        val installedApps = findInstalledApps()
        val inventory = inventoryRepository.load() ?: createStarterInventory(installedApps)
        mutableUiState.update {
            it.copy(installedApps = installedApps, inventory = inventory, isInventoryLoaded = true)
        }
    }

    private suspend fun createStarterInventory(installedApps: List<InstalledApp>): Inventory =
        withContext(backgroundDispatcher) { starterAppFinder.findStarterApps(installedApps) }
            .fold(Inventory()) { inventory, appId -> inventory.pickUp(appId) }
            .also { inventoryRepository.save(it) }

    private suspend fun followBattery() {
        batteryMonitor.batteryPercentage.collect { percentage ->
            mutableUiState.update { it.copy(batteryPercentage = percentage) }
        }
    }

    private suspend fun findInstalledApps(): List<InstalledApp> =
        withContext(backgroundDispatcher) { appCatalog.findInstalledApps() }
}
