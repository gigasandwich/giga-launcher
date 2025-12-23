package mg.giga.launcher.apps

import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.core.graphics.drawable.toBitmap
import mg.giga.launcher.icons.IconEffect
import mg.giga.launcher.pictures.toBitmap
import mg.giga.launcher.pictures.toPixelImage

fun interface AppIconLoader {
    fun loadIcon(appId: AppId): Bitmap?
}

class PackageManagerAppIconLoader(
    private val packageManager: PackageManager,
    private val iconEffect: IconEffect,
    private val iconSideLength: Int = 64,
) : AppIconLoader {
    override fun loadIcon(appId: AppId): Bitmap? {
        val componentName = appId.toComponentName() ?: return null
        return try {
            val originalIcon = packageManager.getActivityIcon(componentName)
            val pixelImage = originalIcon.toBitmap(iconSideLength, iconSideLength).toPixelImage()
            iconEffect.applyTo(pixelImage).toBitmap()
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }
    }
}
