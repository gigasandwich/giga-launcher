package mg.giga.launcher.apps

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent

fun interface AppOpener {
    fun open(appId: AppId): Boolean
}

class IntentAppOpener(private val context: Context) : AppOpener {
    override fun open(appId: AppId): Boolean {
        val componentName = appId.toComponentName() ?: return false
        val openAppIntent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(componentName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)

        return try {
            context.startActivity(openAppIntent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
}
