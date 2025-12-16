package mg.giga.launcher.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import mg.giga.launcher.apps.AppIconLoader
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.inventory.SLOTS_PER_PAGE
import mg.giga.launcher.ui.components.AppIcon
import mg.giga.launcher.ui.components.metalFrame
import mg.giga.launcher.ui.theme.LocalPalette

private const val SLOTS_PER_ROW = 2

@Composable
fun InventoryPages(
    uiState: HomeUiState,
    iconLoader: AppIconLoader,
    onSlotTapped: (slotIndex: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pages = uiState.inventory.pages
    val pagerState = rememberPagerState { pages.size }

    Column(modifier.metalFrame().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { pageIndex ->
            InventoryPage(
                firstSlotIndex = pageIndex * SLOTS_PER_PAGE,
                appIds = pages[pageIndex],
                uiState = uiState,
                iconLoader = iconLoader,
                onSlotTapped = onSlotTapped,
            )
        }
        if (pages.size > 1) {
            Text(text = "${pagerState.currentPage + 1} / ${pages.size}")
        }
    }
}

@Composable
private fun InventoryPage(
    firstSlotIndex: Int,
    appIds: List<AppId?>,
    uiState: HomeUiState,
    iconLoader: AppIconLoader,
    onSlotTapped: (slotIndex: Int) -> Unit,
) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        appIds.chunked(SLOTS_PER_ROW).forEachIndexed { rowIndex, rowAppIds ->
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rowAppIds.forEachIndexed { columnIndex, appId ->
                    val slotIndex = firstSlotIndex + rowIndex * SLOTS_PER_ROW + columnIndex
                    InventorySlot(
                        slotNumber = slotIndex + 1,
                        appId = appId,
                        appName = appId?.let { uiState.findAppName(it) },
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
    appName: String?,
    isSelected: Boolean,
    iconLoader: AppIconLoader,
    onTapped: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPalette.current
    val slotContent = if (appId == null) "empty" else appName ?: MISSING_ITEM_NAME
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .background(if (isSelected) palette.accent.copy(alpha = 0.3f) else palette.background)
            .border(2.dp, if (isSelected) palette.accent else palette.darkCase)
            .clickable(role = Role.Button, onClick = onTapped)
            .semantics {
                contentDescription = "Slot $slotNumber, $slotContent"
                selected = isSelected
            },
    ) {
        if (appId != null) {
            AppIcon(
                appId = appId,
                iconLoader = iconLoader,
                modifier = Modifier.padding(10.dp).fillMaxWidth().aspectRatio(1f, matchHeightConstraintsFirst = true),
            )
        }
    }
}
