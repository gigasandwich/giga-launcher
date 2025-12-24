package mg.giga.launcher.apps

import android.content.Intent
import android.content.pm.PackageManager
import android.provider.MediaStore

fun interface StarterAppFinder {
    fun findStarterApps(installedApps: List<InstalledApp>): List<AppId>
}

fun interface RoleAppFinder {
    fun findRoleApps(installedApps: List<InstalledApp>): Map<AppRole, AppId>
}

class DefaultAppFinder(private val packageManager: PackageManager) : StarterAppFinder, RoleAppFinder {
    private val intentsByRole = mapOf(
        AppRole.Phone to Intent(Intent.ACTION_DIAL),
        AppRole.Messages to openCategory(Intent.CATEGORY_APP_MESSAGING),
        AppRole.Music to openCategory(Intent.CATEGORY_APP_MUSIC),
        AppRole.Browser to openCategory(Intent.CATEGORY_APP_BROWSER),
    )

    override fun findRoleApps(installedApps: List<InstalledApp>): Map<AppRole, AppId> =
        intentsByRole.mapNotNull { (role, intent) ->
            findDefaultApp(intent, installedApps)?.let { appId -> role to appId }
        }.toMap()

    override fun findStarterApps(installedApps: List<InstalledApp>): List<AppId> {
        val camera = findDefaultApp(Intent(MediaStore.ACTION_IMAGE_CAPTURE), installedApps)
        return (findRoleApps(installedApps).values + listOfNotNull(camera)).distinct()
    }

    private fun findDefaultApp(intent: Intent, installedApps: List<InstalledApp>): AppId? {
        val defaultActivity = packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo
        return installedApps.firstOrNull { app ->
            app.id.toComponentName()?.packageName == defaultActivity?.packageName
        }?.id
    }

    private fun openCategory(category: String) = Intent(Intent.ACTION_MAIN).addCategory(category)
}
