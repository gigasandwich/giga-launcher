package mg.giga.launcher.hiding

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import mg.giga.launcher.items.Item
import mg.giga.launcher.storage.StoredItem
import mg.giga.launcher.ui.components.MetalButton
import mg.giga.launcher.ui.components.ScreenFrame
import mg.giga.launcher.ui.components.SearchableList

@Composable
fun ChooseAppToHideScreen(items: List<Item>, onChosen: (Item) -> Unit, onClose: () -> Unit, modifier: Modifier = Modifier) {
    ScreenFrame(title = "Hide which app?", modifier = modifier) {
        SearchableList(items.filterNot { it.isHidden }, Item::name, Modifier.weight(1f)) { item ->
            StoredItem(name = item.name, details = item.description, picture = item.picture) {
                MetalButton("Hide", { onChosen(item) }, Modifier.semantics { contentDescription = "Hide ${item.name}" })
            }
        }
        MetalButton("Back", onClose, Modifier.fillMaxWidth())
    }
}
