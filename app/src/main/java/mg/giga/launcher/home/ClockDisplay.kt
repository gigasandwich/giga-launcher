package mg.giga.launcher.home

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import mg.giga.launcher.ui.theme.LocalPalette

private const val MILLIS_PER_MINUTE = 60_000L

@Composable
fun ClockDisplay(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val currentTime by produceState(initialValue = Date()) {
        while (true) {
            value = Date()
            delay(MILLIS_PER_MINUTE - System.currentTimeMillis() % MILLIS_PER_MINUTE)
        }
    }
    val datePattern = DateFormat.getBestDateTimePattern(Locale.getDefault(), "EEEEMMMMd")
    Column(modifier, Arrangement.Center, Alignment.CenterHorizontally) {
        Text(
            text = DateFormat.getTimeFormat(context).format(currentTime).substringBefore(' '),
            style = MaterialTheme.typography.displayLarge,
            maxLines = 1,
        )
        Text(
            text = DateFormat.format(datePattern, currentTime).toString(),
            style = MaterialTheme.typography.bodyMedium,
            color = LocalPalette.current.secondaryText,
            textAlign = TextAlign.Center,
        )
    }
}
