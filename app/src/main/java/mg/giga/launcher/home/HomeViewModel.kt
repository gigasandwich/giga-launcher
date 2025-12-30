package mg.giga.launcher.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.battery.BatteryMonitor
import mg.giga.launcher.folders.FolderKeeper
import mg.giga.launcher.hiding.ItemPair
import mg.giga.launcher.hiding.findItemHiddenBehind
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.items.Item
import mg.giga.launcher.items.findItem
import mg.giga.launcher.messages.MessageInbox
import mg.giga.launcher.messages.countMessages
import mg.giga.launcher.navigation.LauncherScreen
import mg.giga.launcher.navigation.ScreenNavigator
import mg.giga.launcher.settings.LauncherSettings
import mg.giga.launcher.state.ItemCatalog
import mg.giga.launcher.state.ItemLauncher
import mg.giga.launcher.state.MessageBoard
import mg.giga.launcher.state.SavedState

class HomeViewModel(
    private val itemCatalog: ItemCatalog,
    private val inventory: SavedState<Inventory>,
    settings: SavedState<LauncherSettings>,
    private val itemLauncher: ItemLauncher,
    private val messageBoard: MessageBoard,
    private val batteryMonitor: BatteryMonitor,
    private val navigator: ScreenNavigator,
    private val folderKeeper: FolderKeeper,
    messageInbox: MessageInbox,
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = mutableUiState.asStateFlow()
    private var batteryJob: Job? = null

    init {
        updateStateFrom(itemCatalog.items) { state, items -> state.copy(items = items) }
        updateStateFrom(inventory.value.filterNotNull()) { state, currentInventory ->
            state.copy(inventory = currentInventory, isInventoryLoaded = true)
        }
        updateStateFrom(settings.value.filterNotNull()) { state, currentSettings ->
            state.copy(settings = currentSettings)
        }
        updateStateFrom(itemLauncher.lastOpenedItemId) { state, itemId -> state.copy(lastOpenedItemId = itemId) }
        updateStateFrom(messageBoard.message) { state, message -> state.copy(message = message) }
        val messageCounts = combine(
            messageInbox.messages, itemCatalog.items, itemCatalog.defaultApps, ::countMessages,
        )
        updateStateFrom(messageCounts) { state, counts -> state.copy(messageCounts = counts) }
    }

    fun onScreenShown() {
        itemCatalog.refresh()
        batteryJob?.cancel()
        batteryJob = updateStateFrom(batteryMonitor.batteryPercentage) { state, percentage ->
            state.copy(batteryPercentage = percentage)
        }
    }

    fun onScreenHidden() {
        batteryJob?.cancel()
    }

    fun tapSlot(slotIndex: Int) {
        val currentState = uiState.value
        val selectedSlotIndex = currentState.selectedSlotIndex
        val isSlotEmpty = currentState.inventory.slots.getOrNull(slotIndex) == null
        when {
            selectedSlotIndex != null && currentState.slotMode == SlotMode.Moving -> moveItem(selectedSlotIndex, slotIndex)
            currentState.slotMode == SlotMode.Combining -> combineSelectedItemWith(slotIndex)
            isSlotEmpty -> openStorageFor(slotIndex)
            selectedSlotIndex == slotIndex -> clearSelection()
            else -> selectSlot(slotIndex)
        }
    }

    fun clearSelection() = selectSlot(null)

    fun equipSelectedItem() {
        val currentState = uiState.value
        if (currentState.selectedItemId == null) return
        val item = currentState.selectedItem
        if (item == null) {
            messageBoard.show("This can't be opened. It may have been uninstalled.")
        } else {
            equip(item)
        }
    }

    fun equip(item: Item) {
        clearSelection()
        val imitatedAppId = item.imitatedAppId
        when {
            !item.needsCode -> itemLauncher.launch(item)
            imitatedAppId != null -> itemLauncher.launchImitatedApp(imitatedAppId)
            item.isHidden -> messageBoard.show("Nothing happens.")
            else -> messageBoard.show("Can't use as is.")
        }
    }

    fun startMovingSelectedItem() = startMode(SlotMode.Moving)

    fun startCombiningSelectedItem() = startMode(SlotMode.Combining)

    fun inspectSelectedItem() {
        uiState.value.selectedItemId?.let(::inspect)
    }

    fun inspect(itemId: AppId) {
        messageBoard.clear()
        navigator.open(LauncherScreen.Inspect(itemId))
    }

    fun editSelectedItem() {
        val item = uiState.value.selectedItem ?: return
        navigator.open(findEditingScreen(item))
    }

    fun dropSelectedItem() {
        val slotIndex = uiState.value.selectedSlotIndex ?: return
        clearSelection()
        inventory.change { it.drop(slotIndex) }
    }

    fun undoDrop() = inventory.change { it.undoDrop() }

    fun moveItem(fromSlotIndex: Int, toSlotIndex: Int) {
        selectSlot(null)
        inventory.change { it.swapSlots(fromSlotIndex, toSlotIndex) }
    }

    private fun combineSelectedItemWith(slotIndex: Int) {
        val currentState = uiState.value
        val firstItem = currentState.selectedItem
        val secondItem = currentState.inventory.slots.getOrNull(slotIndex)?.let { currentState.items.findItem(it) }
        clearSelection()
        if (firstItem == null || secondItem == null || firstItem.id == secondItem.id) return

        val hiddenItem = currentState.items.findItemHiddenBehind(ItemPair(firstItem.id, secondItem.id))
        val isFolderLocked = listOf(firstItem, secondItem).any { it.isFolder && it.needsCode }
        when {
            hiddenItem != null -> itemLauncher.launch(hiddenItem)
            isFolderLocked -> messageBoard.show("Can't use as is.")
            else -> {
                folderKeeper.putTogether(movedItemId = firstItem.id, targetItemId = secondItem.id)
                messageBoard.show("${firstItem.name} and ${secondItem.name} are in one folder now.")
            }
        }
    }

    private fun openStorageFor(slotIndex: Int) {
        clearSelection()
        navigator.open(LauncherScreen.Storage(targetSlotIndex = slotIndex))
    }

    private fun startMode(slotMode: SlotMode) {
        if (uiState.value.selectedItemId == null) return
        messageBoard.clear()
        mutableUiState.update { it.copy(slotMode = slotMode) }
    }

    private fun selectSlot(slotIndex: Int?) {
        messageBoard.clear()
        inventory.change { it.copy(lastDroppedItem = null) }
        mutableUiState.update { it.copy(selectedSlotIndex = slotIndex, slotMode = SlotMode.Selecting) }
    }

    private fun <Value> updateStateFrom(source: Flow<Value>, update: (HomeUiState, Value) -> HomeUiState): Job =
        source.onEach { value -> mutableUiState.update { update(it, value) } }.launchIn(viewModelScope)
}
