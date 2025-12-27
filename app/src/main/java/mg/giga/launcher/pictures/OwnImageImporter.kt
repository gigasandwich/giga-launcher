package mg.giga.launcher.pictures

import android.content.ContentResolver
import android.net.Uri
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mg.giga.launcher.items.ItemPicture
import mg.giga.launcher.settings.LauncherSettings
import mg.giga.launcher.state.SavedState

class OwnImageImporter(
    private val contentResolver: ContentResolver,
    private val ownImageStore: OwnImageStore,
    private val settings: SavedState<LauncherSettings>,
    private val coroutineScope: CoroutineScope,
    private val backgroundDispatcher: CoroutineDispatcher,
) {
    fun add(imageAddresses: List<Uri>, onFirstImageReady: (ItemPicture.OwnImage) -> Unit) {
        coroutineScope.launch {
            val fileNames = withContext(backgroundDispatcher) { imageAddresses.mapNotNull(::saveCopy) }
            settings.change { it.copy(ownImageFileNames = fileNames + it.ownImageFileNames) }
            fileNames.firstOrNull()?.let { onFirstImageReady(ItemPicture.OwnImage(it)) }
        }
    }

    private fun saveCopy(imageAddress: Uri): String? = try {
        ownImageStore.saveCopy { contentResolver.openInputStream(imageAddress) }
    } catch (_: IOException) {
        null
    } catch (_: SecurityException) {
        null
    }
}
