package mg.giga.launcher.hiding

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import mg.giga.launcher.items.Item
import mg.giga.launcher.storage.StoredItem
import mg.giga.launcher.ui.components.MetalButton
import mg.giga.launcher.ui.components.ScreenFrame
import mg.giga.launcher.ui.components.sunkenScreen

@Composable
fun ChooseAppToHideScreen(items: List<Item>, onChosen: (Item) -> Unit, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val visibleItems = items.filterNot { it.isHidden }.sortedBy { it.name.lowercase() }
    ScreenFrame(title = "Hide which app?", modifier = modifier) {
        LazyColumn(Modifier.weight(1f).fillMaxWidth().sunkenScreen().padding(6.dp)) {
            items(visibleItems, key = { it.id.value }) { item ->
                StoredItem(name = item.name, details = item.description, picture = item.picture) {
                    MetalButton("Hide", { onChosen(item) }, Modifier.semantics { contentDescription = "Hide ${item.name}" })
                }
            }
        }
        MetalButton("Back", onClose, Modifier.fillMaxWidth())
    }
}
