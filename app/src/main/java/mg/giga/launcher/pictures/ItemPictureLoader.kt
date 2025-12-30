package mg.giga.launcher.pictures

import android.graphics.Bitmap
import mg.giga.launcher.apps.AppIconLoader
import mg.giga.launcher.items.ItemPicture

fun interface ItemPictureLoader {
    fun load(picture: ItemPicture): Bitmap?
}

class StoredItemPictureLoader(
    private val appIconLoader: AppIconLoader,
    private val ownImageStore: OwnImageStore,
) : ItemPictureLoader {
    override fun load(picture: ItemPicture): Bitmap? = when (picture) {
        is ItemPicture.AppIcon -> appIconLoader.loadIcon(picture.appId)
        is ItemPicture.OwnImage -> ownImageStore.load(picture.fileName)
        is ItemPicture.PaperFolder -> paintPaperFolder(picture.itemPictures.mapNotNull(::load))
    }
}
