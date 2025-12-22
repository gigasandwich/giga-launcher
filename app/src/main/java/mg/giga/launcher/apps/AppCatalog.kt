package mg.giga.launcher.apps

import android.content.ComponentName
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo

interface AppCatalog {
    fun findInstalledApps(): List<InstalledApp>
}

class PackageManagerAppCatalog(
    private val packageManager: PackageManager,
    private val launcherPackageName: String,
    private val findCategoryTitle: (ApplicationInfo?) -> String? = { null },
) : AppCatalog {
    override fun findInstalledApps(): List<InstalledApp> {
        val openableActivities = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(openableActivities, 0)
            .filter { it.activityInfo.packageName != launcherPackageName }
            .map { it.toInstalledApp() }
            .distinctBy { it.id }
            .sortedByName()
    }

    private fun ResolveInfo.toInstalledApp() = InstalledApp(
        id = ComponentName(activityInfo.packageName, activityInfo.name).toAppId(),
        name = loadLabel(packageManager).toString(),
        category = findCategoryTitle(activityInfo.applicationInfo),
    )
}
