package mg.giga.launcher.transfer

import android.content.ContentResolver
import android.net.Uri
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.pictures.OwnImageStore
import mg.giga.launcher.settings.LauncherSettings
import mg.giga.launcher.state.SavedState
import mg.giga.launcher.state.StartingInventory

private const val LARGEST_FILE_BYTES = 20_000_000

data class TransferState(val waitingSetup: SharedSetup? = null, val message: String? = null)

class SetupBackup(
    private val contentResolver: ContentResolver,
    private val settingsTransfer: SettingsTransfer,
    private val ownImageStore: OwnImageStore,
    private val settings: SavedState<LauncherSettings>,
    private val inventory: SavedState<Inventory>,
    private val startingInventory: StartingInventory,
    private val coroutineScope: CoroutineScope,
    private val backgroundDispatcher: CoroutineDispatcher,
) {
    private val mutableState = MutableStateFlow(TransferState())
    val state: StateFlow<TransferState> = mutableState.asStateFlow()

    fun exportTo(fileAddress: Uri, includesHiddenApps: Boolean) {
        val currentSettings = settings.value.value ?: return
        val currentInventory = inventory.value.value ?: return
        coroutineScope.launch {
            val wasWritten = withContext(backgroundDispatcher) {
                val text = settingsTransfer.write(currentSettings, currentInventory, includesHiddenApps)
                tryFileAccess { contentResolver.openOutputStream(fileAddress)?.use { it.write(text.toByteArray()) } } != null
            }
            showMessage(if (wasWritten) "Exported. Your code is not in the file." else "The file could not be written.")
        }
    }

    fun openFile(fileAddress: Uri) {
        coroutineScope.launch {
            val sharedSetup = withContext(backgroundDispatcher) { readText(fileAddress)?.let(settingsTransfer::read) }
            mutableState.value = if (sharedSetup == null) {
                TransferState(message = "This file is not a launcher setup.")
            } else {
                TransferState(waitingSetup = sharedSetup)
            }
        }
    }

    fun useWaitingSetup() {
        val sharedSetup = state.value.waitingSetup ?: return
        val currentSettings = settings.value.value ?: return
        coroutineScope.launch {
            val receivedSetup = withContext(backgroundDispatcher) { settingsTransfer.receive(sharedSetup, currentSettings) }
            settings.change { receivedSetup.settings }
            inventory.change { receivedSetup.inventory }
            showMessage("Imported.")
        }
    }

    fun forgetWaitingSetup() {
        mutableState.value = TransferState()
    }

    fun resetEverything() {
        coroutineScope.launch {
            val firstInventory = startingInventory.createWithStarterApps()
            settings.change { LauncherSettings() }
            inventory.change { firstInventory }
            withContext(backgroundDispatcher) { ownImageStore.deleteAll() }
            showMessage("Everything is like new. Hidden apps are visible again.")
        }
    }

    private fun showMessage(message: String) {
        mutableState.value = TransferState(message = message)
    }

    private fun readText(fileAddress: Uri): String? = tryFileAccess {
        contentResolver.openInputStream(fileAddress)?.use { file ->
            val limitedBytes = ByteArray(LARGEST_FILE_BYTES + 1)
            var byteCount = 0
            while (byteCount < limitedBytes.size) {
                val readCount = file.read(limitedBytes, byteCount, limitedBytes.size - byteCount)
                if (readCount < 0) break
                byteCount += readCount
            }
            if (byteCount > LARGEST_FILE_BYTES) null else String(limitedBytes, 0, byteCount)
        }
    }

    private fun <Result> tryFileAccess(access: () -> Result?): Result? = try {
        access()
    } catch (_: IOException) {
        null
    } catch (_: SecurityException) {
        null
    }
}
