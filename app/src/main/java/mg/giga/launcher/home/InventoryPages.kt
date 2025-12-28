package mg.giga.launcher.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import mg.giga.launcher.inventory.SLOTS_PER_PAGE
import mg.giga.launcher.items.Item
import mg.giga.launcher.items.findItem
import mg.giga.launcher.ui.components.ItemImage
import mg.giga.launcher.ui.components.sunkenScreen
import mg.giga.launcher.ui.theme.LocalPalette

private val PICTURE_SIZE = 66.dp
private val COMBINING_COLOR = Color(0xFF33E04A)

@Composable
fun InventoryPages(
    uiState: HomeUiState,
    slotsPerRow: Int,
    onSlotTapped: (slotIndex: Int) -> Unit,
    onItemMoved: (fromSlotIndex: Int, toSlotIndex: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pages = uiState.inventory.pages
    val pagerState = rememberPagerState { pages.size }
    val dragState = remember { ItemDragState() }

    Column(modifier) {
        Box(
            Modifier.weight(1f).sunkenScreen().draggableItems(
                dragState = dragState,
                pagerState = pagerState,
                slotsPerRow = slotsPerRow,
                hasItem = { slotIndex -> uiState.inventory.slots.getOrNull(slotIndex) != null },
                onItemMoved = onItemMoved,
            ),
        ) {
            HorizontalPager(state = pagerState) { pageIndex ->
                InventoryPage(pageIndex, slotsPerRow, uiState, dragState, onSlotTapped)
            }
            DraggedItem(uiState, dragState)
        }
        PageArrows(pagerState)
    }
}

@Composable
private fun DraggedItem(uiState: HomeUiState, dragState: ItemDragState) {
    val draggedItemId = dragState.draggedSlotIndex?.let { uiState.inventory.slots.getOrNull(it) } ?: return
    val draggedItem = uiState.items.findItem(draggedItemId) ?: return
    ItemImage(
        picture = draggedItem.picture,
        modifier = Modifier
            .offset {
                val halfPicture = PICTURE_SIZE.toPx() / 2
                val fingerPosition = dragState.fingerPosition
                IntOffset((fingerPosition.x - halfPicture).toInt(), (fingerPosition.y - halfPicture * 1.5f).toInt())
            }
            .size(PICTURE_SIZE),
    )
}

@Composable
private fun PageArrows(pagerState: PagerState) {
    val coroutineScope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage
    fun turnTo(pageIndex: Int) {
        coroutineScope.launch { pagerState.animateScrollToPage(pageIndex) }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        PageArrow("<", "Previous page", isEnabled = currentPage > 0) { turnTo(currentPage - 1) }
        Text(
            text = "Page ${currentPage + 1} of ${pagerState.pageCount}",
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        PageArrow(">", "Next page", isEnabled = currentPage < pagerState.pageCount - 1) { turnTo(currentPage + 1) }
    }
}

@Composable
private fun PageArrow(symbol: String, description: String, isEnabled: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .sizeIn(minWidth = 40.dp, minHeight = 36.dp)
            .alpha(if (isEnabled) 1f else 0.38f)
            .clickable(enabled = isEnabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
    ) {
        Text(text = symbol, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun InventoryPage(
    pageIndex: Int,
    slotsPerRow: Int,
    uiState: HomeUiState,
    dragState: ItemDragState,
    onSlotTapped: (slotIndex: Int) -> Unit,
) {
    val itemIds = uiState.inventory.pages.getOrNull(pageIndex) ?: return
    Column(Modifier.fillMaxSize()) {
        itemIds.chunked(slotsPerRow).forEachIndexed { rowIndex, rowItemIds ->
            Row(Modifier.weight(1f)) {
                rowItemIds.forEachIndexed { columnIndex, itemId ->
                    val slotIndex = pageIndex * SLOTS_PER_PAGE + rowIndex * slotsPerRow + columnIndex
                    InventorySlot(
                        slotNumber = slotIndex + 1,
                        isEmpty = itemId == null,
                        item = itemId?.let { uiState.items.findItem(it) },
                        areItemsLoaded = uiState.items.isNotEmpty(),
                        messageCount = itemId?.let { uiState.messageCounts[it] } ?: 0,
                        highlightColor = findHighlightColor(slotIndex, uiState, dragState),
                        isDragged = slotIndex == dragState.draggedSlotIndex,
                        isSelected = slotIndex == uiState.selectedSlotIndex,
                        onTapped = { onSlotTapped(slotIndex) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun findHighlightColor(slotIndex: Int, uiState: HomeUiState, dragState: ItemDragState): Color? = when {
    slotIndex == dragState.targetSlotIndex -> LocalPalette.current.lightCase
    slotIndex != uiState.selectedSlotIndex -> null
    uiState.slotMode == SlotMode.Combining -> COMBINING_COLOR
    else -> LocalPalette.current.accent
}

@Composable
private fun InventorySlot(
    slotNumber: Int,
    isEmpty: Boolean,
    item: Item?,
    areItemsLoaded: Boolean,
    messageCount: Int,
    highlightColor: Color?,
    isDragged: Boolean,
    isSelected: Boolean,
    onTapped: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val itemName = item?.name ?: if (areItemsLoaded) MISSING_ITEM_NAME else ""
    val highlight = highlightColor?.let { Modifier.background(it.copy(alpha = 0.24f)).border(2.dp, it) } ?: Modifier
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .then(highlight)
            .clickable(role = Role.Button, onClick = onTapped)
            .semantics {
                contentDescription = "Slot $slotNumber, ${if (isEmpty) "empty" else itemName}"
                selected = isSelected
            }
            .alpha(if (isDragged) 0.3f else 1f)
            .padding(3.dp),
    ) {
        if (isEmpty) {
            Text(text = "+", style = MaterialTheme.typography.titleLarge, color = LocalPalette.current.lightPanel)
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Box(Modifier.weight(1f, fill = false).size(PICTURE_SIZE)) {
                    item?.let { ItemImage(it.picture, Modifier.fillMaxSize()) }
                    if (messageCount > 0) MessageCount(messageCount, Modifier.align(Alignment.BottomStart))
                }
                Text(
                    text = itemName,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (item?.asksForCode == true) CodeTag(Modifier.align(Alignment.TopEnd))
        }
    }
}

@Composable
private fun CodeTag(modifier: Modifier = Modifier) {
    Text(
        text = "Code",
        style = MaterialTheme.typography.titleSmall,
        color = Color(0xFFFFB3AA),
        modifier = modifier.background(Color.Black).padding(horizontal = 4.dp),
    )
}

@Composable
private fun MessageCount(messageCount: Int, modifier: Modifier = Modifier) {
    Text(
        text = messageCount.toString(),
        style = MaterialTheme.typography.titleMedium,
        color = Color(0xFF3DF053),
        modifier = modifier,
    )
}
