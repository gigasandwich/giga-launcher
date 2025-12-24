package mg.giga.launcher.apps

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.graphics.drawable.Drawable
import org.robolectric.Shadows.shadowOf

class FakePhone(context: Context) {
    private val packageManager = shadowOf(context.packageManager)

    fun install(packageName: String, appName: String, icon: Drawable? = null): AppId {
        val mainActivity = ComponentName(packageName, "$packageName.MainActivity")
        packageManager.addOrUpdateActivity(
            ActivityInfo().apply {
                this.packageName = packageName
                name = mainActivity.className
                nonLocalizedLabel = appName
                exported = true
            },
        )
        packageManager.addIntentFilterForActivity(
            mainActivity,
            IntentFilter(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                addCategory(Intent.CATEGORY_DEFAULT)
            },
        )
        icon?.let { packageManager.addActivityIcon(mainActivity, it) }
        return mainActivity.toAppId()
    }

    fun installDefaultDialer(packageName: String, appName: String, icon: Drawable? = null): AppId {
        val dialerId = install(packageName, appName, icon)
        packageManager.addIntentFilterForActivity(
            checkNotNull(dialerId.toComponentName()),
            IntentFilter(Intent.ACTION_DIAL).apply { addCategory(Intent.CATEGORY_DEFAULT) },
        )
        return dialerId
    }

    fun installLauncher(packageName: String, appName: String): AppId {
        val launcherId = install(packageName, appName)
        packageManager.addIntentFilterForActivity(
            checkNotNull(launcherId.toComponentName()),
            IntentFilter(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                addCategory(Intent.CATEGORY_DEFAULT)
            },
        )
        return launcherId
    }
}
