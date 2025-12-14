package mg.giga.launcher.apps

import android.content.Intent
import android.content.pm.PackageManager
import android.provider.MediaStore

fun interface StarterAppFinder {
    fun findStarterApps(installedApps: List<InstalledApp>): List<AppId>
}

class DefaultAppsStarterFinder(private val packageManager: PackageManager) : StarterAppFinder {
    private val everydayIntents = listOf(
        Intent(Intent.ACTION_DIAL),
        Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MESSAGING),
        Intent(MediaStore.ACTION_IMAGE_CAPTURE),
        Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_BROWSER),
    )

    override fun findStarterApps(installedApps: List<InstalledApp>): List<AppId> {
        val defaultPackageNames = everydayIntents.mapNotNull { intent ->
            packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName
        }
        return defaultPackageNames.distinct().mapNotNull { packageName ->
            installedApps.firstOrNull { it.id.toComponentName()?.packageName == packageName }?.id
        }
    }
}
