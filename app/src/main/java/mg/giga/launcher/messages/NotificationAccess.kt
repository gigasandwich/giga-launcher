package mg.giga.launcher.messages

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings

fun openNotificationAccess(context: Context) {
    try {
        context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
    } catch (_: ActivityNotFoundException) {
        context.startActivity(Intent(Settings.ACTION_SETTINGS))
    }
}
