package mg.giga.launcher.apps

import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toBitmap
import mg.giga.launcher.icons.IconEffect
import mg.giga.launcher.icons.PixelImage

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

    private fun Bitmap.toPixelImage(): PixelImage {
        val argbColors = IntArray(width * height)
        getPixels(argbColors, 0, width, 0, 0, width, height)
        return PixelImage(argbColors, sideLength = width)
    }

    private fun PixelImage.toBitmap(): Bitmap = createBitmap(sideLength, sideLength).also { bitmap ->
        bitmap.setPixels(argbColors, 0, sideLength, 0, 0, sideLength, sideLength)
    }
}
