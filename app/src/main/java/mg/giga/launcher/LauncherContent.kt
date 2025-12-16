package mg.giga.launcher

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mg.giga.launcher.apps.AppIconLoader
import mg.giga.launcher.home.HomeActions
import mg.giga.launcher.home.HomeScreen
import mg.giga.launcher.home.HomeViewModel

@Composable
fun LauncherContent(homeViewModel: HomeViewModel, iconLoader: AppIconLoader) {
    val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()

    LifecycleStartEffect(homeViewModel) {
        homeViewModel.refreshInstalledApps()
        onStopOrDispose { }
    }
    BackHandler { homeViewModel.clearSelection() }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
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
            ),
            modifier = Modifier.safeDrawingPadding(),
        )
    }
}
