package mg.giga.launcher.storage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.combos.Combo
import mg.giga.launcher.combos.ItemPair
import mg.giga.launcher.items.Item
import mg.giga.launcher.items.findItem
import mg.giga.launcher.ui.components.Choice
import mg.giga.launcher.ui.components.ChoiceField
import mg.giga.launcher.ui.components.MetalButton
import mg.giga.launcher.ui.components.brassCase
import mg.giga.launcher.ui.components.sunkenScreen

@Composable
fun ColumnScope.CombosTab(
    items: List<Item>,
    combos: List<Combo>,
    onComboSaved: (ItemPair, List<AppId>) -> String,
    onComboDeleted: (Combo) -> Unit,
) {
    fun nameOf(itemId: AppId) = items.findItem(itemId)?.takeUnless { it.isOutOfSight }?.name ?: "Missing item"
    LazyColumn(Modifier.weight(1f).fillMaxWidth().sunkenScreen().padding(6.dp)) {
        if (combos.isEmpty()) {
            item { Text(text = "No combos yet.", modifier = Modifier.padding(8.dp)) }
        }
        items(combos) { combo ->
            val pairName = "${nameOf(combo.firstItemId)} + ${nameOf(combo.secondItemId)}"
            StoredItem(
                name = pairName,
                details = "Opens ${combo.openedItemIds.joinToString(" and ", transform = ::nameOf)}",
                picture = items.findItem(combo.firstItemId)?.picture,
            ) {
                MetalButton(
                    text = "Delete",
                    onClick = { onComboDeleted(combo) },
                    modifier = Modifier.semantics { contentDescription = "Delete $pairName" },
                )
            }
        }
    }
    NewCombo(items.filterNot { it.isHidden || it.needsCode }.sortedBy { it.name.lowercase() }, onComboSaved)
}

@Composable
private fun NewCombo(freeItems: List<Item>, onComboSaved: (ItemPair, List<AppId>) -> String) {
    var firstItemId by remember { mutableStateOf<AppId?>(null) }
    var secondItemId by remember { mutableStateOf<AppId?>(null) }
    var openedItemId by remember { mutableStateOf<AppId?>(null) }
    var otherOpenedItemId by remember { mutableStateOf<AppId?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    val itemChoices = freeItems.map { Choice(it.id, it.name) }

    fun saveCombo() {
        val first = firstItemId
        val second = secondItemId
        val openedItemIds = listOfNotNull(openedItemId, otherOpenedItemId)
        message = if (first == null || second == null || openedItemIds.isEmpty()) {
            "Pick two items and what they open."
        } else {
            onComboSaved(ItemPair(first, second), openedItemIds)
        }
    }

    Column(Modifier.fillMaxWidth().brassCase(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = "New combo", style = MaterialTheme.typography.titleLarge)
        TwoChoices {
            ChoiceField("First item", itemChoices, firstItemId, { firstItemId = it }, Modifier.weight(1f))
            Text(text = "+")
            ChoiceField("Second item", itemChoices, secondItemId, { secondItemId = it }, Modifier.weight(1f))
        }
        Text(text = "Opens")
        TwoChoices {
            ChoiceField("App to open", itemChoices, openedItemId, { openedItemId = it }, Modifier.weight(1f))
            Text(text = "+")
            ChoiceField(
                label = "Second app to open",
                choices = listOf(Choice(null, "Nothing else")) + itemChoices,
                selectedValue = otherOpenedItemId,
                onChosen = { otherOpenedItemId = it },
                modifier = Modifier.weight(1f),
            )
        }
        MetalButton("Save combo", ::saveCombo, Modifier.fillMaxWidth(), isHighlighted = true)
        message?.let { Text(text = it, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
    }
}

@Composable
private fun TwoChoices(content: @Composable RowScope.() -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        content = content,
    )
}
