package mg.giga.launcher.home

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.folders.FolderKeeper
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.items.Hiding
import mg.giga.launcher.items.ItemChanges
import mg.giga.launcher.messages.NotificationInbox
import mg.giga.launcher.navigation.CodePurpose
import mg.giga.launcher.navigation.LauncherScreen
import mg.giga.launcher.state.LauncherFixture
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private lateinit var launcher: LauncherFixture
    private lateinit var viewModel: HomeViewModel
    private val uiState get() = viewModel.uiState.value

    @Before
    fun startWithPhoneAndCamera() {
        launcher = LauncherFixture()
        Dispatchers.setMain(launcher.testDispatcher)
        launcher.inventory.change { Inventory().pickUp(launcher.phone).pickUp(launcher.camera) }
        viewModel = HomeViewModel(
            itemCatalog = launcher.itemCatalog,
            inventory = launcher.inventory,
            settings = launcher.settings,
            itemLauncher = launcher.itemLauncher,
            messageBoard = launcher.messageBoard,
            batteryMonitor = launcher.batteryMonitor,
            navigator = launcher.navigator,
            folderKeeper = FolderKeeper(launcher.settings, launcher.inventory) { "1" },
            messageInbox = NotificationInbox(),
        )
    }

    @After
    fun restoreDispatcher() = Dispatchers.resetMain()

    @Test
    fun `tapping an item selects it and tapping again closes its options`() {
        viewModel.tapSlot(0)
        assertEquals(launcher.phone, uiState.selectedItemId)

        viewModel.tapSlot(0)
        assertNull(uiState.selectedItemId)
    }

    @Test
    fun `tapping an empty slot opens storage for that slot`() {
        viewModel.tapSlot(5)

        assertEquals(LauncherScreen.Storage(targetSlotIndex = 5), launcher.navigator.openScreens.value.last())
        assertNull(uiState.selectedSlotIndex)
    }

    @Test
    fun `equip opens the app and remembers it as last used`() {
        viewModel.tapSlot(1)

        viewModel.equipSelectedItem()

        assertEquals(listOf(launcher.camera), launcher.openedApps)
        assertEquals(launcher.camera, uiState.lastOpenedItemId)
        assertNull(uiState.selectedSlotIndex)
    }

    @Test
    fun `equipping an uninstalled app says so`() {
        launcher.uninstalledApps += launcher.phone
        viewModel.tapSlot(0)

        viewModel.equipSelectedItem()

        assertEquals("This can't be opened. It may have been uninstalled.", uiState.message)
        assertNull(uiState.lastOpenedItemId)
    }

    @Test
    fun `move swaps the selected item with the next tapped slot`() {
        viewModel.tapSlot(0)
        viewModel.startMovingSelectedItem()

        viewModel.tapSlot(1)

        assertEquals(listOf(launcher.camera, launcher.phone), uiState.inventory.slots.take(2))
        assertEquals(SlotMode.Selecting, uiState.slotMode)
        assertEquals(uiState.inventory, launcher.savedInventory)
    }

    @Test
    fun `move does nothing without a selected item`() {
        viewModel.startMovingSelectedItem()

        assertEquals(SlotMode.Selecting, uiState.slotMode)
    }

    @Test
    fun `a dropped item can be brought back`() {
        viewModel.tapSlot(0)

        viewModel.dropSelectedItem()
        assertFalse(uiState.inventory.isCarrying(launcher.phone))

        viewModel.undoDrop()
        assertEquals(launcher.phone, uiState.inventory.slots[0])
    }

    @Test
    fun `combining two items opens the app hidden behind them`() {
        val hiding = Hiding.BehindCombination(launcher.phone, launcher.camera)
        launcher.settings.change { it.withItemChanges(launcher.maps, ItemChanges(hiding = hiding)) }
        viewModel.tapSlot(0)
        viewModel.startCombiningSelectedItem()

        viewModel.tapSlot(1)

        assertEquals(listOf(launcher.maps), launcher.openedApps)
        assertEquals(SlotMode.Selecting, uiState.slotMode)
    }

    @Test
    fun `combining two items puts them in a folder that opens`() {
        combineFirstTwoItems()
        assertEquals(listOf(null, AppId("custom:1")), uiState.inventory.slots.take(2))

        viewModel.tapSlot(1)
        viewModel.equipSelectedItem()

        assertEquals(LauncherScreen.Folder(AppId("custom:1")), launcher.navigator.openScreens.value.last())
        assertNull(uiState.lastOpenedItemId)
    }

    @Test
    fun `a locked folder can't be opened by combining it`() {
        combineFirstTwoItems()
        launcher.lock(AppId("custom:1"))
        launcher.inventory.change { it.pickUp(launcher.maps) }

        combineFirstTwoItems()

        assertEquals("Can't use as is.", uiState.message)
        assertEquals(listOf(launcher.maps, AppId("custom:1")), uiState.inventory.slots.take(2))
    }

    @Test
    fun `a locked item can't be used before it is inspected`() {
        launcher.lock(launcher.phone)
        viewModel.tapSlot(0)

        viewModel.equipSelectedItem()

        assertEquals("Can't use as is.", uiState.message)
        assertEquals(LauncherScreen.Home, launcher.navigator.openScreens.value.last())
        assertEquals(emptyList<Any>(), launcher.openedApps)
    }

    @Test
    fun `a disguised app opens the app it looks like`() {
        launcher.disguise(launcher.phone, imitatedAppId = launcher.maps)
        viewModel.tapSlot(0)

        viewModel.equipSelectedItem()

        assertEquals(listOf(launcher.maps), launcher.openedApps)
        assertNull(uiState.lastOpenedItemId)
    }

    @Test
    fun `editing a disguised app asks for the code`() {
        launcher.disguise(launcher.phone, imitatedAppId = null)
        viewModel.tapSlot(0)

        viewModel.editSelectedItem()

        val expectedScreen = LauncherScreen.EnterCode(CodePurpose.EditItem(launcher.phone))
        assertEquals(expectedScreen, launcher.navigator.openScreens.value.last())
    }

    @Test
    fun `battery is only followed while the screen is visible`() {
        assertEquals(0, launcher.battery.subscriptionCount.value)

        viewModel.onScreenShown()
        viewModel.onScreenShown()
        launcher.battery.value = 12
        assertEquals(1, launcher.battery.subscriptionCount.value)
        assertEquals(12, uiState.batteryPercentage)

        viewModel.onScreenHidden()
        assertEquals(0, launcher.battery.subscriptionCount.value)
    }

    private fun combineFirstTwoItems() {
        viewModel.tapSlot(0)
        viewModel.startCombiningSelectedItem()
        viewModel.tapSlot(1)
    }
}
