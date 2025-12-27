package mg.giga.launcher

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.home.HomeActions
import mg.giga.launcher.home.HomeScreen
import mg.giga.launcher.home.HomeUiState
import mg.giga.launcher.home.HomeViewModel
import mg.giga.launcher.inspect.InspectScreen
import mg.giga.launcher.items.findItem
import mg.giga.launcher.navigation.CodePurpose
import mg.giga.launcher.navigation.LauncherScreen
import mg.giga.launcher.security.CodeEntryViewModel
import mg.giga.launcher.security.KeypadScreen
import mg.giga.launcher.settings.LauncherSettings
import mg.giga.launcher.storage.StorageActions
import mg.giga.launcher.storage.StorageScreen
import mg.giga.launcher.ui.components.LocalItemPictureLoader
import mg.giga.launcher.ui.components.televisionScanlines
import mg.giga.launcher.ui.theme.GigalauncherTheme
import mg.giga.launcher.ui.theme.toPalette

@Composable
fun LauncherContent(
    appContainer: AppContainer,
    homeViewModel: HomeViewModel,
    codeEntryViewModel: CodeEntryViewModel,
) {
    val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val openScreens by appContainer.navigator.openScreens.collectAsStateWithLifecycle()
    val savedSettings by appContainer.settings.value.collectAsStateWithLifecycle()
    val settings = savedSettings ?: LauncherSettings()

    LifecycleStartEffect(homeViewModel) {
        homeViewModel.onScreenShown()
        onStopOrDispose { homeViewModel.onScreenHidden() }
    }
    BackHandler {
        when (openScreens.last()) {
            LauncherScreen.Home -> homeViewModel.clearSelection()
            else -> appContainer.navigator.goBack()
        }
    }

    GigalauncherTheme(remember(settings.colors) { settings.colors.toPalette() }) {
        CompositionLocalProvider(LocalItemPictureLoader provides appContainer.itemPictureLoader) {
            val screenModifier = Modifier.safeDrawingPadding()
            val surfaceModifier = Modifier.fillMaxSize()
            Surface(
                modifier = if (settings.hasScanlines) surfaceModifier.televisionScanlines() else surfaceModifier,
                color = MaterialTheme.colorScheme.background,
            ) {
                when (val screen = openScreens.last()) {
                    LauncherScreen.Home -> HomeScreen(uiState, createHomeActions(appContainer, homeViewModel), screenModifier)
                    is LauncherScreen.Storage -> StorageScreen(
                        screen = screen,
                        items = uiState.items,
                        inventory = uiState.inventory,
                        combos = settings.combos,
                        actions = createStorageActions(appContainer, screen),
                        modifier = screenModifier,
                    )
                    is LauncherScreen.Inspect -> InspectedItem(screen.itemId, uiState, appContainer, homeViewModel, screenModifier)
                    is LauncherScreen.EnterCode -> {
                        val codeState by codeEntryViewModel.state.collectAsStateWithLifecycle()
                        LaunchedEffect(screen.purpose) { codeEntryViewModel.start(screen.purpose) }
                        KeypadScreen(
                            state = codeState,
                            onDigitEntered = codeEntryViewModel::enterDigit,
                            onCleared = codeEntryViewModel::clearDigits,
                            onClose = appContainer.navigator::goBack,
                            modifier = screenModifier,
                        )
                    }
                }
            }
        }
    }
}

private fun createHomeActions(appContainer: AppContainer, homeViewModel: HomeViewModel) = HomeActions(
    onSlotTapped = homeViewModel::tapSlot,
    onItemMoved = homeViewModel::moveItem,
    onEquip = homeViewModel::equipSelectedItem,
    onCombine = homeViewModel::startCombiningSelectedItem,
    onInspect = homeViewModel::inspectSelectedItem,
    onMove = homeViewModel::startMovingSelectedItem,
    onDrop = homeViewModel::dropSelectedItem,
    onUndoDrop = homeViewModel::undoDrop,
    onCancel = homeViewModel::clearSelection,
    onOpenStorage = {
        homeViewModel.clearSelection()
        appContainer.navigator.open(LauncherScreen.Storage())
    },
    onExit = { appContainer.launcherSwitcher.switchTo(appContainer.settings.value.value?.otherLauncherId) },
)

private fun createStorageActions(appContainer: AppContainer, screen: LauncherScreen.Storage): StorageActions {
    val navigator = appContainer.navigator
    return StorageActions(
        onPickUp = { itemId -> appContainer.storageKeeper.pickUp(itemId, screen.targetSlotIndex) },
        onTabChosen = { tab -> navigator.replaceCurrent(screen.copy(tab = tab)) },
        onComboSaved = appContainer.storageKeeper::saveCombo,
        onComboDeleted = appContainer.storageKeeper::deleteCombo,
        onClose = navigator::goHome,
    )
}

@Composable
private fun InspectedItem(
    itemId: AppId,
    uiState: HomeUiState,
    appContainer: AppContainer,
    homeViewModel: HomeViewModel,
    modifier: Modifier,
) {
    val item = uiState.items.findItem(itemId) ?: return CloseMissingItem(appContainer)
    InspectScreen(
        item = item,
        message = uiState.message,
        onEquip = {
            if (!item.needsCode) appContainer.navigator.goHome()
            homeViewModel.equip(item)
        },
        onEnterCode = { appContainer.navigator.open(LauncherScreen.EnterCode(CodePurpose.OpenItem(itemId))) },
        onClose = appContainer.navigator::goBack,
        modifier = modifier,
    )
}

@Composable
private fun CloseMissingItem(appContainer: AppContainer) {
    LaunchedEffect(Unit) { appContainer.navigator.goBack() }
}
