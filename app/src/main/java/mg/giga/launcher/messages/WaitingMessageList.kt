package mg.giga.launcher.messages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import mg.giga.launcher.ui.components.sunkenScreen

@Composable
fun WaitingMessageList(messages: List<WaitingMessage>, onOpened: (WaitingMessage) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxWidth().sunkenScreen().padding(6.dp)) {
        items(messages) { message ->
            Column(Modifier.fillMaxWidth().clickable { onOpened(message) }.padding(6.dp)) {
                Text(text = message.sender, style = MaterialTheme.typography.titleMedium)
                Text(text = message.text, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
