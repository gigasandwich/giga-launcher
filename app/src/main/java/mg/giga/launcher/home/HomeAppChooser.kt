package mg.giga.launcher.home

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings

fun interface HomeAppChooser {
    fun open()
}

class SettingsHomeAppChooser(private val context: Context) : HomeAppChooser {
    override fun open() {
        try {
            openSettings(Settings.ACTION_HOME_SETTINGS)
        } catch (_: ActivityNotFoundException) {
            openSettings(Settings.ACTION_SETTINGS)
        }
    }

    private fun openSettings(settingsAction: String) {
        context.startActivity(Intent(settingsAction).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
