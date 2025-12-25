package mg.giga.launcher.pictures

import android.graphics.Bitmap
import android.util.LruCache
import mg.giga.launcher.items.ItemPicture

class CachedItemPictureLoader(
    private val originalLoader: ItemPictureLoader,
    maximumPictureCount: Int = 200,
) : ItemPictureLoader {
    private val cachedPictures = LruCache<ItemPicture, Bitmap>(maximumPictureCount)

    override fun load(picture: ItemPicture): Bitmap? =
        cachedPictures.get(picture) ?: originalLoader.load(picture)?.also { cachedPictures.put(picture, it) }
}
