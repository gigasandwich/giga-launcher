package mg.giga.launcher.state

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import mg.giga.launcher.apps.AppCatalog
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.InstalledApp
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.inventory.InventoryRepository
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StartingInventoryTest {
    private val phone = AppId("phone")
    private val inventoryRepository = InMemoryInventoryRepository()
    private val startingInventory = StartingInventory(
        inventoryRepository = inventoryRepository,
        appCatalog = object : AppCatalog {
            override fun findInstalledApps() = listOf(InstalledApp(phone, "Phone"))
        },
        starterAppFinder = { installedApps -> installedApps.map { it.id } },
        backgroundDispatcher = UnconfinedTestDispatcher(),
    )

    @Test
    fun `first start carries the starter apps and saves them`() = runTest {
        assertEquals(Inventory().pickUp(phone), startingInventory.load())
        assertEquals(Inventory().pickUp(phone), inventoryRepository.savedInventory)
    }

    @Test
    fun `an inventory emptied by the user stays empty`() = runTest {
        inventoryRepository.savedInventory = Inventory()

        assertEquals(Inventory(), startingInventory.load())
    }

    private class InMemoryInventoryRepository : InventoryRepository {
        var savedInventory: Inventory? = null

        override suspend fun load(): Inventory? = savedInventory

        override suspend fun save(inventory: Inventory) {
            savedInventory = inventory
        }
    }
}
