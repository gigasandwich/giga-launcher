package mg.giga.launcher

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mg.giga.launcher.apps.AppIconLoader
import mg.giga.launcher.apps.LauncherSwitcher
import mg.giga.launcher.home.HomeActions
import mg.giga.launcher.home.HomeScreen
import mg.giga.launcher.home.HomeViewModel
import mg.giga.launcher.storage.StorageScreen
import mg.giga.launcher.ui.components.televisionScanlines

@Composable
fun LauncherContent(
    homeViewModel: HomeViewModel,
    iconLoader: AppIconLoader,
    launcherSwitcher: LauncherSwitcher,
) {
    val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    var isStorageOpen by rememberSaveable { mutableStateOf(false) }

    LifecycleStartEffect(homeViewModel) {
        homeViewModel.onScreenShown()
        onStopOrDispose { homeViewModel.onScreenHidden() }
    }
    BackHandler {
        if (isStorageOpen) isStorageOpen = false else homeViewModel.clearSelection()
    }

    Surface(modifier = Modifier.fillMaxSize().televisionScanlines(), color = MaterialTheme.colorScheme.background) {
        if (isStorageOpen) {
            StorageScreen(
                installedApps = uiState.installedApps,
                inventory = uiState.inventory,
                iconLoader = iconLoader,
                onPickUp = homeViewModel::pickUp,
                onClose = { isStorageOpen = false },
                modifier = Modifier.safeDrawingPadding(),
            )
        } else {
            HomeScreen(
                uiState = uiState,
                iconLoader = iconLoader,
                actions = HomeActions(
                    onSlotTapped = homeViewModel::tapSlot,
                    onEquip = homeViewModel::equipSelectedItem,
                    onMove = homeViewModel::startMovingSelectedItem,
                    onDrop = homeViewModel::dropSelectedItem,
                    onUndoDrop = homeViewModel::undoDrop,
                    onCancelMove = homeViewModel::clearSelection,
                    onOpenStorage = {
                        homeViewModel.clearSelection()
                        isStorageOpen = true
                    },
                    onExit = { launcherSwitcher.switchTo(null) },
                ),
                modifier = Modifier.safeDrawingPadding(),
            )
        }
    }
}
