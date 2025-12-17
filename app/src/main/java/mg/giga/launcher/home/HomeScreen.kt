package mg.giga.launcher.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mg.giga.launcher.apps.AppIconLoader
import mg.giga.launcher.ui.components.MetalButton
import mg.giga.launcher.ui.components.metalFrame

data class HomeActions(
    val onSlotTapped: (slotIndex: Int) -> Unit,
    val onEquip: () -> Unit,
    val onMove: () -> Unit,
    val onDrop: () -> Unit,
    val onUndoDrop: () -> Unit,
    val onCancelMove: () -> Unit,
    val onOpenStorage: () -> Unit,
    val onExit: () -> Unit,
)

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    iconLoader: AppIconLoader,
    actions: HomeActions,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(
                modifier = Modifier.weight(0.42f).fillMaxHeight().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ConditionPanel(uiState.batteryPercentage, Modifier.fillMaxWidth())
                if (uiState.selectedAppId != null) {
                    ItemOptions(
                        isMovingItem = uiState.isMovingItem,
                        onEquip = actions.onEquip,
                        onMove = actions.onMove,
                        onDrop = actions.onDrop,
                        onCancelMove = actions.onCancelMove,
                    )
                }
            }
            InventoryPages(
                uiState = uiState,
                iconLoader = iconLoader,
                onSlotTapped = actions.onSlotTapped,
                modifier = Modifier.weight(0.58f).fillMaxHeight(),
            )
        }
        DescriptionPanel(
            description = describeHomeState(uiState),
            canUndoDrop = uiState.selectedAppId == null && uiState.inventory.lastDroppedItem != null,
            onUndoDrop = actions.onUndoDrop,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetalButton(text = "Storage", onClick = actions.onOpenStorage, modifier = Modifier.weight(1f))
            MetalButton(text = "Exit", onClick = actions.onExit, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun DescriptionPanel(description: ItemDescription, canUndoDrop: Boolean, onUndoDrop: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 88.dp).metalFrame().padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(text = description.title, style = MaterialTheme.typography.titleMedium)
            Text(text = description.details)
        }
        if (canUndoDrop) {
            MetalButton(text = "Undo", onClick = onUndoDrop)
        }
    }
}
