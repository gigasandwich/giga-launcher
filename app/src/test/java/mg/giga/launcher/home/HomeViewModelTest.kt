package mg.giga.launcher.home

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import mg.giga.launcher.apps.AppCatalog
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.InstalledApp
import mg.giga.launcher.battery.BatteryMonitor
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.inventory.InventoryRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val phone = AppId("phone")
    private val camera = AppId("camera")
    private val maps = AppId("maps")

    private val testDispatcher = UnconfinedTestDispatcher()
    private val inventoryRepository = InMemoryInventoryRepository()
    private val battery = MutableStateFlow<Int?>(80)
    private val openedApps = mutableListOf<AppId>()
    private val uninstalledApps = mutableSetOf<AppId>()

    @Before
    fun useTestDispatcher() = Dispatchers.setMain(testDispatcher)

    @After
    fun restoreDispatcher() = Dispatchers.resetMain()

    @Test
    fun `first start carries the starter apps and saves them`() {
        val viewModel = createViewModel(savedInventory = null)

        assertEquals(listOf(phone, camera), viewModel.uiState.value.inventory.slots.filterNotNull())
        assertEquals(viewModel.uiState.value.inventory, inventoryRepository.savedInventory)
    }

    @Test
    fun `an inventory emptied by the user stays empty`() {
        val viewModel = createViewModel(savedInventory = Inventory())

        assertEquals(Inventory(), viewModel.uiState.value.inventory)
    }

    @Test
    fun `tapping an item selects it and tapping again closes its options`() {
        val viewModel = createViewModel()

        viewModel.tapSlot(0)
        assertEquals(phone, viewModel.uiState.value.selectedAppId)

        viewModel.tapSlot(0)
        assertNull(viewModel.uiState.value.selectedAppId)
    }

    @Test
    fun `tapping an empty slot closes the options`() {
        val viewModel = createViewModel()
        viewModel.tapSlot(0)

        viewModel.tapSlot(5)

        assertNull(viewModel.uiState.value.selectedSlotIndex)
    }

    @Test
    fun `equip opens the app and remembers it as last used`() {
        val viewModel = createViewModel()
        viewModel.tapSlot(1)

        viewModel.equipSelectedItem()

        assertEquals(listOf(camera), openedApps)
        assertEquals(camera, viewModel.uiState.value.lastOpenedAppId)
        assertNull(viewModel.uiState.value.selectedSlotIndex)
    }

    @Test
    fun `equipping an uninstalled app keeps it selected so it can be dropped`() {
        uninstalledApps += phone
        val viewModel = createViewModel()
        viewModel.tapSlot(0)

        viewModel.equipSelectedItem()

        assertEquals(phone, viewModel.uiState.value.unavailableAppId)
        assertEquals(phone, viewModel.uiState.value.selectedAppId)
        assertNull(viewModel.uiState.value.lastOpenedAppId)
    }

    @Test
    fun `move swaps the selected item with the next tapped slot`() {
        val viewModel = createViewModel()
        viewModel.tapSlot(0)
        viewModel.startMovingSelectedItem()

        viewModel.tapSlot(1)

        assertEquals(listOf(camera, phone), viewModel.uiState.value.inventory.slots.take(2))
        assertFalse(viewModel.uiState.value.isMovingItem)
        assertEquals(viewModel.uiState.value.inventory, inventoryRepository.savedInventory)
    }

    @Test
    fun `move does nothing without a selected item`() {
        val viewModel = createViewModel()

        viewModel.startMovingSelectedItem()

        assertFalse(viewModel.uiState.value.isMovingItem)
    }

    @Test
    fun `a dropped item can be brought back`() {
        val viewModel = createViewModel()
        viewModel.tapSlot(0)

        viewModel.dropSelectedItem()
        assertFalse(viewModel.uiState.value.inventory.isCarrying(phone))

        viewModel.undoDrop()
        assertEquals(phone, viewModel.uiState.value.inventory.slots[0])
        assertEquals(viewModel.uiState.value.inventory, inventoryRepository.savedInventory)
    }

    @Test
    fun `picking up an app saves it`() {
        val viewModel = createViewModel()

        viewModel.pickUp(maps)

        assertTrue(checkNotNull(inventoryRepository.savedInventory).isCarrying(maps))
    }

    @Test
    fun `battery changes reach the screen`() {
        val viewModel = createViewModel()
        viewModel.onScreenShown()

        battery.value = 12

        assertEquals(12, viewModel.uiState.value.batteryPercentage)
    }

    @Test
    fun `battery is only followed while the screen is visible`() {
        val viewModel = createViewModel()
        assertEquals(0, battery.subscriptionCount.value)

        viewModel.onScreenShown()
        viewModel.onScreenShown()
        assertEquals(1, battery.subscriptionCount.value)

        viewModel.onScreenHidden()
        assertEquals(0, battery.subscriptionCount.value)
    }

    private fun createViewModel(
        savedInventory: Inventory? = Inventory().pickUp(phone).pickUp(camera),
    ): HomeViewModel {
        inventoryRepository.savedInventory = savedInventory
        return HomeViewModel(
            appCatalog = object : AppCatalog {
                override fun findInstalledApps() =
                    listOf(InstalledApp(camera, "Camera"), InstalledApp(maps, "Maps"), InstalledApp(phone, "Phone"))
            },
            starterAppFinder = { listOf(phone, camera) },
            appOpener = { appId -> (appId !in uninstalledApps).also { isOpened -> if (isOpened) openedApps += appId } },
            inventoryRepository = inventoryRepository,
            batteryMonitor = object : BatteryMonitor {
                override val batteryPercentage = battery
            },
            backgroundDispatcher = testDispatcher,
        )
    }

    private class InMemoryInventoryRepository : InventoryRepository {
        var savedInventory: Inventory? = null

        override suspend fun load(): Inventory? = savedInventory

        override suspend fun save(inventory: Inventory) {
            savedInventory = inventory
        }
    }
}
