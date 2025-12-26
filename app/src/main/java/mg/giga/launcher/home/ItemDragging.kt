package mg.giga.launcher.home

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.delay
import mg.giga.launcher.inventory.SLOTS_PER_PAGE
import mg.giga.launcher.inventory.SlotGrid

private const val PAGE_TURN_DELAY_MILLIS = 600L
private const val PAGE_TURN_EDGE_SHARE = 0.1f

class ItemDragState {
    var draggedSlotIndex by mutableStateOf<Int?>(null)
    var targetSlotIndex by mutableStateOf<Int?>(null)
    var fingerPosition by mutableStateOf(Offset.Zero)
    var pageTurnDirection by mutableStateOf(0)

    fun stop() {
        draggedSlotIndex = null
        targetSlotIndex = null
        pageTurnDirection = 0
    }
}

@Composable
fun Modifier.draggableItems(
    dragState: ItemDragState,
    pagerState: PagerState,
    slotsPerRow: Int,
    hasItem: (slotIndex: Int) -> Boolean,
    onItemMoved: (fromSlotIndex: Int, toSlotIndex: Int) -> Unit,
): Modifier {
    val currentHasItem by rememberUpdatedState(hasItem)
    val currentOnItemMoved by rememberUpdatedState(onItemMoved)

    LaunchedEffect(dragState.pageTurnDirection) {
        while (dragState.pageTurnDirection != 0) {
            delay(PAGE_TURN_DELAY_MILLIS)
            val nextPage = pagerState.currentPage + dragState.pageTurnDirection
            if (nextPage in 0 until pagerState.pageCount) pagerState.animateScrollToPage(nextPage)
        }
    }

    return pointerInput(slotsPerRow) {
        val slotGrid = SlotGrid(size.width.toFloat(), size.height.toFloat(), slotsPerRow)
        fun findSlotAt(position: Offset): Int? =
            slotGrid.findSlotAt(position.x, position.y)?.let { pagerState.currentPage * SLOTS_PER_PAGE + it }

        detectDragGesturesAfterLongPress(
            onDragStart = { position ->
                dragState.fingerPosition = position
                dragState.draggedSlotIndex = findSlotAt(position)?.takeIf { currentHasItem(it) }
            },
            onDrag = { change, movement ->
                if (dragState.draggedSlotIndex != null) {
                    change.consume()
                    dragState.fingerPosition += movement
                    dragState.targetSlotIndex = findSlotAt(dragState.fingerPosition)
                    dragState.pageTurnDirection = when {
                        dragState.fingerPosition.x < size.width * PAGE_TURN_EDGE_SHARE -> -1
                        dragState.fingerPosition.x > size.width * (1 - PAGE_TURN_EDGE_SHARE) -> 1
                        else -> 0
                    }
                }
            },
            onDragEnd = {
                val fromSlotIndex = dragState.draggedSlotIndex
                val toSlotIndex = dragState.targetSlotIndex
                dragState.stop()
                if (fromSlotIndex != null && toSlotIndex != null && fromSlotIndex != toSlotIndex) {
                    currentOnItemMoved(fromSlotIndex, toSlotIndex)
                }
            },
            onDragCancel = dragState::stop,
        )
    }
}
