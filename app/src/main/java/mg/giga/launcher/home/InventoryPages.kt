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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import mg.giga.launcher.apps.AppIconLoader
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.inventory.SLOTS_PER_PAGE
import mg.giga.launcher.ui.components.AppIcon
import mg.giga.launcher.ui.components.sunkenScreen
import mg.giga.launcher.ui.theme.LocalPalette

@Composable
fun InventoryPages(
    uiState: HomeUiState,
    slotsPerRow: Int,
    iconLoader: AppIconLoader,
    onSlotTapped: (slotIndex: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pages = uiState.inventory.pages
    val pagerState = rememberPagerState { pages.size }

    Column(modifier) {
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f).sunkenScreen()) { pageIndex ->
            InventoryPage(
                firstSlotIndex = pageIndex * SLOTS_PER_PAGE,
                appIds = pages[pageIndex],
                slotsPerRow = slotsPerRow,
                uiState = uiState,
                iconLoader = iconLoader,
                onSlotTapped = onSlotTapped,
            )
        }
        PageArrows(pagerState)
    }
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
    firstSlotIndex: Int,
    appIds: List<AppId?>,
    slotsPerRow: Int,
    uiState: HomeUiState,
    iconLoader: AppIconLoader,
    onSlotTapped: (slotIndex: Int) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        appIds.chunked(slotsPerRow).forEachIndexed { rowIndex, rowAppIds ->
            Row(Modifier.weight(1f)) {
                rowAppIds.forEachIndexed { columnIndex, appId ->
                    val slotIndex = firstSlotIndex + rowIndex * slotsPerRow + columnIndex
                    InventorySlot(
                        slotNumber = slotIndex + 1,
                        appId = appId,
                        appName = appId?.let { uiState.findAppName(it) } ?: MISSING_ITEM_NAME,
                        isSelected = slotIndex == uiState.selectedSlotIndex,
                        iconLoader = iconLoader,
                        onTapped = { onSlotTapped(slotIndex) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun InventorySlot(
    slotNumber: Int,
    appId: AppId?,
    appName: String,
    isSelected: Boolean,
    iconLoader: AppIconLoader,
    onTapped: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPalette.current
    val selectionModifier = if (isSelected) {
        Modifier.background(palette.accent.copy(alpha = 0.24f)).border(2.dp, palette.accent)
    } else {
        Modifier
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .then(selectionModifier)
            .clickable(role = Role.Button, onClick = onTapped)
            .semantics {
                contentDescription = "Slot $slotNumber, ${if (appId == null) "empty" else appName}"
                selected = isSelected
            }
            .padding(3.dp),
    ) {
        if (appId == null) {
            Text(text = "+", style = MaterialTheme.typography.titleLarge, color = palette.lightPanel)
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                AppIcon(appId, iconLoader, Modifier.weight(1f, fill = false).size(66.dp))
                Text(
                    text = appName,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
