package mg.giga.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mg.giga.launcher.items.ItemPicture
import mg.giga.launcher.pictures.ItemPictureLoader

val LocalItemPictureLoader = staticCompositionLocalOf { ItemPictureLoader { null } }

@Composable
fun rememberItemPicture(picture: ItemPicture): ImageBitmap? {
    val pictureLoader = LocalItemPictureLoader.current
    val loadedPicture by produceState<ImageBitmap?>(initialValue = null, picture, pictureLoader) {
        value = withContext(Dispatchers.IO) { pictureLoader.load(picture)?.asImageBitmap() }
    }
    return loadedPicture
}

@Composable
fun ItemImage(picture: ItemPicture, modifier: Modifier = Modifier) {
    val loadedPicture = rememberItemPicture(picture)
    if (loadedPicture == null) {
        Box(modifier)
    } else {
        Image(loadedPicture, contentDescription = null, filterQuality = FilterQuality.None, modifier = modifier)
    }
}
