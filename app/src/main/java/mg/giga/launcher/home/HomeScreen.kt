package mg.giga.launcher.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import mg.giga.launcher.battery.BatteryCondition
import mg.giga.launcher.items.Item
import mg.giga.launcher.settings.HomeBlock
import mg.giga.launcher.settings.HomeLayout
import mg.giga.launcher.ui.components.ItemImage
import mg.giga.launcher.ui.components.MetalButton
import mg.giga.launcher.ui.components.brassCase
import mg.giga.launcher.ui.components.sunkenScreen

data class HomeActions(
    val onSlotTapped: (slotIndex: Int) -> Unit = {},
    val onItemMoved: (fromSlotIndex: Int, toSlotIndex: Int) -> Unit = { _, _ -> },
    val onEquip: () -> Unit = {},
    val onCombine: () -> Unit = {},
    val onInspect: () -> Unit = {},
    val onEdit: () -> Unit = {},
    val onMove: () -> Unit = {},
    val onDrop: () -> Unit = {},
    val onUndoDrop: () -> Unit = {},
    val onCancel: () -> Unit = {},
    val onOpenStorage: () -> Unit = {},
    val onOpenSetup: () -> Unit = {},
    val onExit: () -> Unit = {},
)

@Composable
fun HomeScreen(uiState: HomeUiState, actions: HomeActions, modifier: Modifier = Modifier) {
    val isCritical = uiState.batteryPercentage?.let { BatteryCondition.fromPercentage(it) } == BatteryCondition.Critical
    Column(
        modifier = Modifier.fillMaxSize().criticalGlow(isCritical).then(modifier).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        when (uiState.settings.layout) {
            HomeLayout.SideColumn -> SideColumnBlocks(uiState, actions)
            HomeLayout.Stacked -> StackedBlocks(uiState, actions)
        }
    }
}

@Composable
private fun ColumnScope.SideColumnBlocks(uiState: HomeUiState, actions: HomeActions) {
    StatusBlock(uiState, actions)
    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            OptionsBlock(uiState, actions, optionsPerRow = 1)
            ItemPicture(uiState.selectedItem ?: uiState.droppedItem, Modifier.weight(1f).fillMaxWidth())
        }
        Column(
            modifier = Modifier.width(176.dp).fillMaxHeight().brassCase(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            MetalButton(
                text = "Exit",
                onClick = actions.onExit,
                minimumHeight = 50.dp,
                textStyle = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                SmallMenuButton("Storage", actions.onOpenStorage)
                SmallMenuButton("Setup", actions.onOpenSetup)
            }
            InventoryPages(
                uiState = uiState,
                slotsPerRow = 2,
                onSlotTapped = actions.onSlotTapped,
                onItemMoved = actions.onItemMoved,
                modifier = Modifier.weight(1f),
            )
        }
    }
    DescriptionBlock(uiState, actions, Modifier.fillMaxWidth().height(if (uiState.canUndoDrop) 142.dp else 112.dp))
}

@Composable
private fun ColumnScope.StackedBlocks(uiState: HomeUiState, actions: HomeActions) {
    uiState.settings.stackedBlocks.forEach { block ->
        when (block) {
            HomeBlock.Menu -> Row(
                modifier = Modifier.fillMaxWidth().brassCase(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                SmallMenuButton("Storage", actions.onOpenStorage)
                SmallMenuButton("Setup", actions.onOpenSetup)
                SmallMenuButton("Exit", actions.onExit)
            }
            HomeBlock.Description -> Row(
                modifier = Modifier.fillMaxWidth().height(158.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ItemPicture(uiState.selectedItem ?: uiState.droppedItem, Modifier.width(140.dp).fillMaxHeight())
                DescriptionBlock(uiState, actions, Modifier.weight(1f).fillMaxHeight())
            }
            HomeBlock.Items -> InventoryPages(
                uiState = uiState,
                slotsPerRow = 3,
                onSlotTapped = actions.onSlotTapped,
                onItemMoved = actions.onItemMoved,
                modifier = Modifier.weight(1f).fillMaxWidth().brassCase(),
            )
            HomeBlock.Options -> OptionsBlock(uiState, actions, optionsPerRow = 3)
            HomeBlock.Status -> StatusBlock(uiState, actions)
        }
    }
}

@Composable
private fun StatusBlock(uiState: HomeUiState, actions: HomeActions) {
    StatusRow(
        ownerName = uiState.settings.ownerName,
        portraitFileName = uiState.settings.portraitFileName,
        batteryPercentage = uiState.batteryPercentage,
        lastOpenedItem = uiState.lastOpenedItem,
        onPortraitTapped = actions.onOpenSetup,
    )
}

@Composable
private fun OptionsBlock(uiState: HomeUiState, actions: HomeActions, optionsPerRow: Int) {
    val options = if (uiState.slotMode == SlotMode.Selecting) {
        listOf(
            ItemOption(if (uiState.selectedItem?.isFolder == true) "Open" else "Equip", actions.onEquip),
            ItemOption("Combine", actions.onCombine),
            ItemOption("Inspect", actions.onInspect),
            ItemOption("Edit", actions.onEdit),
            ItemOption("Move", actions.onMove),
            ItemOption("Drop", actions.onDrop),
        )
    } else {
        listOf(ItemOption("Cancel", actions.onCancel))
    }
    ItemOptions(
        options = options,
        areEnabled = uiState.selectedItemId != null,
        optionsPerRow = optionsPerRow,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun RowScope.SmallMenuButton(text: String, onClick: () -> Unit) {
    MetalButton(
        text = text,
        onClick = onClick,
        textStyle = MaterialTheme.typography.titleMedium,
        modifier = Modifier.weight(1f),
    )
}

@Composable
private fun ItemPicture(item: Item?, modifier: Modifier = Modifier) {
    if (item == null) {
        ClockDisplay(modifier)
    } else {
        Box(modifier.sunkenScreen().padding(8.dp), contentAlignment = Alignment.Center) {
            ItemImage(item.picture, Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun DescriptionBlock(uiState: HomeUiState, actions: HomeActions, modifier: Modifier = Modifier) {
    val description = describeHomeState(uiState)
    Column(modifier.brassCase(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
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
            if (description.details.isNotEmpty()) Text(text = description.details)
        }
        if (uiState.canUndoDrop) {
            MetalButton(
                text = "Undo",
                onClick = actions.onUndoDrop,
                isHighlighted = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
