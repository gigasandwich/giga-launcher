package mg.giga.launcher.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import mg.giga.launcher.apps.AppIconLoader
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.battery.BatteryCondition
import mg.giga.launcher.ui.components.AppIcon
import mg.giga.launcher.ui.components.MetalButton
import mg.giga.launcher.ui.components.brassCase
import mg.giga.launcher.ui.components.sunkenScreen

private const val SLOTS_PER_ROW_BESIDE_OPTIONS = 2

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
    val isCritical = uiState.batteryPercentage?.let { BatteryCondition.fromPercentage(it) } == BatteryCondition.Critical
    Column(
        modifier = Modifier.fillMaxSize().criticalGlow(isCritical).then(modifier).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        StatusRow(uiState.batteryPercentage, uiState.lastOpenedAppId, iconLoader)
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ItemOptions(
                    options = createItemOptions(uiState.isMovingItem, actions),
                    areEnabled = uiState.selectedAppId != null,
                    modifier = Modifier.fillMaxWidth(),
                )
                ItemPicture(uiState.pictureAppId, iconLoader, Modifier.weight(1f).fillMaxWidth())
            }
            Column(
                modifier = Modifier.width(176.dp).fillMaxHeight().brassCase(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MenuButtons(actions)
                InventoryPages(
                    uiState = uiState,
                    slotsPerRow = SLOTS_PER_ROW_BESIDE_OPTIONS,
                    iconLoader = iconLoader,
                    onSlotTapped = actions.onSlotTapped,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        DescriptionCase(
            description = describeHomeState(uiState),
            canUndoDrop = uiState.selectedAppId == null && uiState.inventory.lastDroppedItem != null,
            onUndoDrop = actions.onUndoDrop,
        )
    }
}

private fun createItemOptions(isMovingItem: Boolean, actions: HomeActions): List<ItemOption> =
    if (isMovingItem) {
        listOf(ItemOption("Cancel", actions.onCancelMove))
    } else {
        listOf(
            ItemOption("Equip", actions.onEquip),
            ItemOption("Move", actions.onMove),
            ItemOption("Drop", actions.onDrop),
        )
    }

@Composable
private fun MenuButtons(actions: HomeActions) {
    MetalButton(
        text = "Exit",
        onClick = actions.onExit,
        minimumHeight = 50.dp,
        textStyle = MaterialTheme.typography.headlineLarge,
        modifier = Modifier.fillMaxWidth(),
    )
    MetalButton(
        text = "Storage",
        onClick = actions.onOpenStorage,
        textStyle = MaterialTheme.typography.titleMedium,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ItemPicture(appId: AppId?, iconLoader: AppIconLoader, modifier: Modifier = Modifier) {
    if (appId == null) {
        ClockDisplay(modifier)
    } else {
        Box(modifier.sunkenScreen().padding(8.dp), contentAlignment = Alignment.Center) {
            AppIcon(appId, iconLoader, Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun DescriptionCase(description: ItemDescription, canUndoDrop: Boolean, onUndoDrop: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().height(if (canUndoDrop) 142.dp else 112.dp).brassCase(),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .sunkenScreen()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 9.dp, vertical = 6.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            Text(text = description.title)
            Text(text = description.details)
        }
        if (canUndoDrop) {
            MetalButton(text = "Undo", onClick = onUndoDrop, isHighlighted = true, modifier = Modifier.fillMaxWidth())
        }
    }
}
