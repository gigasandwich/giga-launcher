package mg.giga.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mg.giga.launcher.apps.AppIconLoader
import mg.giga.launcher.apps.AppId

@Composable
fun AppIcon(appId: AppId, iconLoader: AppIconLoader, modifier: Modifier = Modifier) {
    val icon by produceState<ImageBitmap?>(initialValue = null, appId, iconLoader) {
        value = withContext(Dispatchers.IO) { iconLoader.loadIcon(appId)?.asImageBitmap() }
    }
    val loadedIcon = icon
    if (loadedIcon == null) {
        Box(modifier)
    } else {
        Image(
            bitmap = loadedIcon,
            contentDescription = null,
            filterQuality = FilterQuality.None,
            modifier = modifier,
        )
    }
}
