package mg.giga.launcher.inventory

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first

interface InventoryRepository {
    suspend fun load(): Inventory?
    suspend fun save(inventory: Inventory)
}

class DataStoreInventoryRepository(
    private val dataStore: DataStore<Preferences>,
) : InventoryRepository {
    private val savedSlotsKey = stringPreferencesKey("inventory_slots")

    override suspend fun load(): Inventory? =
        dataStore.data.first()[savedSlotsKey]?.let { savedText -> decodeInventory(savedText) }

    override suspend fun save(inventory: Inventory) {
        dataStore.edit { preferences -> preferences[savedSlotsKey] = encodeInventory(inventory) }
    }
}
