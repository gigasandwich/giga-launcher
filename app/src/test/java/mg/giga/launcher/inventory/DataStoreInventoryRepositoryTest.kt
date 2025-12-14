package mg.giga.launcher.inventory

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.runTest
import mg.giga.launcher.apps.AppId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreInventoryRepositoryTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun `nothing is loaded before the first save`() = runTest {
        withRepository { repository -> assertNull(repository.load()) }
    }

    @Test
    fun `the inventory survives a restart`() = runTest {
        val inventory = Inventory().pickUp(AppId("phone"))

        withRepository { repository -> repository.save(inventory) }

        withRepository { repository -> assertEquals(inventory, repository.load()) }
    }

    @Test
    fun `an emptied inventory is not mistaken for a first start`() = runTest {
        withRepository { repository ->
            repository.save(Inventory())

            assertEquals(Inventory(), repository.load())
        }
    }

    private suspend fun CoroutineScope.withRepository(useRepository: suspend (InventoryRepository) -> Unit) {
        val dataStoreJob = Job()
        val dataStore = PreferenceDataStoreFactory.create(
            scope = CoroutineScope(coroutineContext + dataStoreJob),
            produceFile = { File(temporaryFolder.root, "test.preferences_pb") },
        )
        useRepository(DataStoreInventoryRepository(dataStore))
        dataStoreJob.cancelAndJoin()
    }
}
