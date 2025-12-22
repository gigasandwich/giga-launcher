package mg.giga.launcher.items

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import androidx.core.net.toUri

private const val SECONDS_PER_MINUTE = 60

fun interface LinkOpener {
    fun open(address: String): Boolean
}

fun interface TimerStarter {
    fun start(minutes: Int, label: String): Boolean
}

class BrowserLinkOpener(private val context: Context) : LinkOpener {
    override fun open(address: String): Boolean =
        context.tryStartActivity(Intent(Intent.ACTION_VIEW, normalizeWebAddress(address).toUri()))
}

class ClockTimerStarter(private val context: Context) : TimerStarter {
    override fun start(minutes: Int, label: String): Boolean = context.tryStartActivity(
        Intent(AlarmClock.ACTION_SET_TIMER)
            .putExtra(AlarmClock.EXTRA_LENGTH, minutes * SECONDS_PER_MINUTE)
            .putExtra(AlarmClock.EXTRA_MESSAGE, label)
            .putExtra(AlarmClock.EXTRA_SKIP_UI, true),
    )
}

fun normalizeWebAddress(address: String): String {
    val trimmedAddress = address.trim()
    val hasWebScheme = trimmedAddress.startsWith("http://") || trimmedAddress.startsWith("https://")
    return if (hasWebScheme) trimmedAddress else "https://$trimmedAddress"
}

private fun Context.tryStartActivity(intent: Intent): Boolean = try {
    startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    true
} catch (_: ActivityNotFoundException) {
    false
} catch (_: SecurityException) {
    false
}
