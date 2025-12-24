package mg.giga.launcher.apps

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import mg.giga.launcher.home.HomeAppChooser

private const val SETTINGS_PACKAGE_NAME = "com.android.settings"

interface LauncherSwitcher {
    fun findOtherLaunchers(): List<InstalledApp>
    fun switchTo(launcherId: AppId?)
}

class HomeIntentLauncherSwitcher(
    private val context: Context,
    private val homeAppChooser: HomeAppChooser,
) : LauncherSwitcher {
    private val openHomeScreen = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)

    override fun findOtherLaunchers(): List<InstalledApp> {
        val packageManager = context.packageManager
        return packageManager.queryIntentActivities(openHomeScreen, 0)
            .filter { it.activityInfo.packageName !in setOf(context.packageName, SETTINGS_PACKAGE_NAME) }
            .map { found ->
                val componentName = ComponentName(found.activityInfo.packageName, found.activityInfo.name)
                InstalledApp(componentName.toAppId(), found.loadLabel(packageManager).toString())
            }
    }

    override fun switchTo(launcherId: AppId?) {
        val otherLaunchers = findOtherLaunchers()
        val launcher = otherLaunchers.firstOrNull { it.id == launcherId } ?: otherLaunchers.firstOrNull()
        val componentName = launcher?.id?.toComponentName() ?: return homeAppChooser.open()
        try {
            context.startActivity(
                Intent(openHomeScreen).setComponent(componentName).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        } catch (_: ActivityNotFoundException) {
            homeAppChooser.open()
        } catch (_: SecurityException) {
            homeAppChooser.open()
        }
    }
}
