package mg.giga.launcher.storage

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.combos.Combo
import mg.giga.launcher.combos.ItemPair
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.items.Hiding
import mg.giga.launcher.items.Item
import mg.giga.launcher.items.ItemPicture
import mg.giga.launcher.items.findItem
import mg.giga.launcher.navigation.LauncherScreen
import mg.giga.launcher.navigation.StorageTab
import mg.giga.launcher.ui.components.Choice
import mg.giga.launcher.ui.components.ChoiceButtons
import mg.giga.launcher.ui.components.ItemImage
import mg.giga.launcher.ui.components.LauncherTextField
import mg.giga.launcher.ui.components.MetalButton
import mg.giga.launcher.ui.components.ScreenFrame
import mg.giga.launcher.ui.components.sunkenScreen
import mg.giga.launcher.ui.theme.LocalPalette

data class StorageActions(
    val onPickUp: (AppId) -> Unit = {},
    val onDrop: (AppId) -> Unit = {},
    val onEdit: (Item) -> Unit = {},
    val onTabChosen: (StorageTab) -> Unit = {},
    val onComboSaved: (ItemPair, List<AppId>) -> String = { _, _ -> "" },
    val onComboDeleted: (Combo) -> Unit = {},
    val onShowHiddenApps: () -> Unit = {},
    val onHideAnApp: () -> Unit = {},
    val onCreateItem: () -> Unit = {},
    val onClose: () -> Unit = {},
)

@Composable
fun StorageScreen(
    screen: LauncherScreen.Storage,
    items: List<Item>,
    inventory: Inventory,
    combos: List<Combo>,
    actions: StorageActions,
    modifier: Modifier = Modifier,
) {
    ScreenFrame(title = "Storage", modifier = modifier) {
        ChoiceButtons(StorageTab.entries.map { Choice(it, it.name) }, screen.tab, actions.onTabChosen)
        when (screen.tab) {
            StorageTab.Apps -> StoredItems(items, inventory, actions)
            StorageTab.Combos -> CombosTab(items, combos, actions.onComboSaved, actions.onComboDeleted)
            StorageTab.Hidden -> HiddenItems(items, inventory, screen.areHiddenAppsVisible, actions)
        }
        MetalButton("Back", actions.onClose, Modifier.fillMaxWidth())
    }
}

@Composable
private fun ColumnScope.StoredItems(items: List<Item>, inventory: Inventory, actions: StorageActions) {
    var searchText by rememberSaveable { mutableStateOf("") }
    var letterGroup by rememberSaveable { mutableStateOf(LetterGroup.All) }
    val isSearching = searchText.isNotBlank()
    val foundItems = items.filterNot { it.isHidden }.findInStorage(searchText, letterGroup)

    LauncherTextField(value = searchText, onValueChange = { searchText = it }, label = "Search your apps")
    if (!isSearching) {
        ChoiceButtons(LetterGroup.entries.map { Choice(it, it.label) }, letterGroup) { letterGroup = it }
    }
    LazyColumn(Modifier.weight(1f).fillMaxWidth().sunkenScreen().padding(6.dp)) {
        if (foundItems.isEmpty()) {
            item { Text(text = "No app matches that.", modifier = Modifier.padding(8.dp)) }
        }
        items(foundItems, key = { it.id.value }) { item ->
            val isCarried = inventory.isCarrying(item.id)
            StoredItem(
                name = item.name,
                details = describeStoredItem(item, isCarried),
                picture = item.picture,
                onEdit = { actions.onEdit(item) },
            ) {
                CarryButton(item, item.name, isCarried, actions)
            }
        }
    }
    if (!isSearching) MetalButton("Create an item", actions.onCreateItem, Modifier.fillMaxWidth())
}

@Composable
private fun ColumnScope.HiddenItems(
    items: List<Item>,
    inventory: Inventory,
    areVisible: Boolean,
    actions: StorageActions,
) {
    if (!areVisible) {
        Text("Hidden apps look like something else, or stay out of sight. They never appear under Apps.")
        MetalButton("Enter code to see them", actions.onShowHiddenApps, Modifier.fillMaxWidth(), isHighlighted = true)
        Column(Modifier.weight(1f)) {}
        return
    }
    val hiddenItems = items.filter { it.isHidden }
    LazyColumn(Modifier.weight(1f).fillMaxWidth().sunkenScreen().padding(6.dp)) {
        if (hiddenItems.isEmpty()) {
            item { Text(text = "Nothing is hidden.", modifier = Modifier.padding(8.dp)) }
        }
        items(hiddenItems, key = { it.id.value }) { item ->
            StoredItem(
                name = item.realName,
                details = describeHiding(item, items),
                picture = item.picture,
                onEdit = { actions.onEdit(item) },
            ) {
                if (!item.isOutOfSight) {
                    CarryButton(item, item.realName, inventory.isCarrying(item.id), actions)
                }
            }
        }
    }
    MetalButton("Hide an app", actions.onHideAnApp, Modifier.fillMaxWidth(), isHighlighted = true)
}

private fun describeHiding(hiddenItem: Item, items: List<Item>): String {
    fun nameOf(itemId: AppId) = items.findItem(itemId)?.name ?: "a missing item"
    return when (val hiding = hiddenItem.hiding) {
        is Hiding.BehindCode -> "Looks like ${hiding.disguise.name}. Opens with the code."
        is Hiding.BehindCombination ->
            "Out of sight. Opens with ${nameOf(hiding.firstItemId)} + ${nameOf(hiding.secondItemId)}."
        null -> ""
    }
}

private fun describeStoredItem(item: Item, isCarried: Boolean): String {
    val details = if (item.asksForCode) "Asks for a code" else "Tap to edit"
    return if (isCarried) "Carried. $details" else details
}

@Composable
fun StoredItem(
    name: String,
    details: String,
    picture: ItemPicture?,
    onEdit: (() -> Unit)? = null,
    button: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        picture?.let { ItemImage(it, Modifier.size(44.dp)) }
        val editing = onEdit?.let { Modifier.clickable(onClickLabel = "Edit $name", onClick = it) } ?: Modifier
        Column(Modifier.weight(1f).then(editing)) {
            Text(text = name, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                text = details,
                style = MaterialTheme.typography.bodySmall,
                color = LocalPalette.current.secondaryText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        button()
    }
}

@Composable
private fun CarryButton(item: Item, visibleName: String, isCarried: Boolean, actions: StorageActions) {
    val label = if (isCarried) "Drop" else "Carry"
    MetalButton(
        text = label,
        onClick = { if (isCarried) actions.onDrop(item.id) else actions.onPickUp(item.id) },
        isHighlighted = isCarried,
        modifier = Modifier.width(84.dp).semantics { contentDescription = "$label $visibleName" },
    )
}
