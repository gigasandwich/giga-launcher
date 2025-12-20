package mg.giga.launcher.storage

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import mg.giga.launcher.apps.AppIconLoader
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.InstalledApp
import mg.giga.launcher.apps.matching
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.ui.components.AppIcon
import mg.giga.launcher.ui.components.MetalButton
import mg.giga.launcher.ui.theme.LocalPalette

@Composable
fun StorageScreen(
    installedApps: List<InstalledApp>,
    inventory: Inventory,
    iconLoader: AppIconLoader,
    onPickUp: (AppId) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchText by rememberSaveable { mutableStateOf("") }
    val matchingApps = installedApps.matching(searchText)
    val palette = LocalPalette.current

    Column(modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Storage", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.weight(1f))
            MetalButton(text = "Close", onClick = onClose)
        }
        SearchField(searchText = searchText, onSearchTextChanged = { searchText = it })
        LazyColumn(Modifier.weight(1f).fillMaxWidth().border(2.dp, palette.darkCase).background(palette.darkPanel).padding(6.dp)) {
            if (matchingApps.isEmpty()) {
                item { Text(text = "No app found.", modifier = Modifier.padding(8.dp)) }
            }
            items(matchingApps, key = { app -> app.id.value }) { app ->
                StoredApp(
                    app = app,
                    isCarried = inventory.isCarrying(app.id),
                    iconLoader = iconLoader,
                    onPickUp = { onPickUp(app.id) },
                )
            }
        }
    }
}

@Composable
private fun SearchField(searchText: String, onSearchTextChanged: (String) -> Unit) {
    val palette = LocalPalette.current
    BasicTextField(
        value = searchText,
        onValueChange = onSearchTextChanged,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.text),
        cursorBrush = SolidColor(palette.text),
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Search apps" },
        decorationBox = { textField ->
            Box(Modifier.background(palette.darkPanel).border(2.dp, palette.case).padding(14.dp)) {
                if (searchText.isEmpty()) {
                    Text(text = "Search", color = palette.secondaryText)
                }
                textField()
            }
        },
    )
}

@Composable
private fun StoredApp(app: InstalledApp, isCarried: Boolean, iconLoader: AppIconLoader, onPickUp: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AppIcon(appId = app.id, iconLoader = iconLoader, modifier = Modifier.size(44.dp))
        Text(text = app.name, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        MetalButton(
            text = if (isCarried) "Carried" else "Pick up",
            onClick = onPickUp,
            isEnabled = !isCarried,
            modifier = Modifier.semantics {
                contentDescription = if (isCarried) "${app.name} is carried" else "Pick up ${app.name}"
            },
        )
    }
}
