package mg.giga.launcher.messages

import android.text.format.DateFormat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Date
import mg.giga.launcher.ui.components.sunkenScreen
import mg.giga.launcher.ui.theme.LocalPalette

@Composable
fun WaitingMessageList(messages: List<WaitingMessage>, onOpened: (WaitingMessage) -> Unit, modifier: Modifier = Modifier) {
    val clock = DateFormat.getTimeFormat(LocalContext.current)
    LazyColumn(modifier.fillMaxWidth().sunkenScreen().padding(6.dp)) {
        items(messages) { message ->
            Column(Modifier.fillMaxWidth().clickable { onOpened(message) }.padding(6.dp)) {
                Row {
                    Text(text = message.sender, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Text(
                        text = clock.format(Date(message.receivedAtMillis)),
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalPalette.current.secondaryText,
                    )
                }
                Text(text = message.text, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
