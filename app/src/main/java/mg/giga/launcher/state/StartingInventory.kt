package mg.giga.launcher.state

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import mg.giga.launcher.apps.AppCatalog
import mg.giga.launcher.apps.StarterAppFinder
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.inventory.InventoryRepository

class StartingInventory(
    private val inventoryRepository: InventoryRepository,
    private val appCatalog: AppCatalog,
    private val starterAppFinder: StarterAppFinder,
    private val backgroundDispatcher: CoroutineDispatcher,
) {
    suspend fun load(): Inventory = inventoryRepository.load() ?: createWithStarterApps().also { inventoryRepository.save(it) }

    suspend fun createWithStarterApps(): Inventory = withContext(backgroundDispatcher) {
        starterAppFinder.findStarterApps(appCatalog.findInstalledApps())
            .fold(Inventory()) { inventory, appId -> inventory.pickUp(appId) }
    }
}
