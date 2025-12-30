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
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.custom.CreateItemScreen
import mg.giga.launcher.editing.EditItemActions
import mg.giga.launcher.editing.EditItemScreen
import mg.giga.launcher.folders.FolderActions
import mg.giga.launcher.folders.FolderScreen
import mg.giga.launcher.hiding.ChooseAppToHideScreen
import mg.giga.launcher.hiding.EditHidingActions
import mg.giga.launcher.hiding.EditHidingScreen
import mg.giga.launcher.hiding.createFirstDisguise
import mg.giga.launcher.home.HomeActions
import mg.giga.launcher.home.HomeScreen
import mg.giga.launcher.home.HomeUiState
import mg.giga.launcher.home.HomeViewModel
import mg.giga.launcher.inspect.InspectScreen
import mg.giga.launcher.items.Item
import mg.giga.launcher.items.ItemPicture
import mg.giga.launcher.items.findItem
import mg.giga.launcher.items.findVisibleItems
import mg.giga.launcher.messages.findMessagesOf
import mg.giga.launcher.messages.openNotificationAccess
import mg.giga.launcher.navigation.CodePurpose
import mg.giga.launcher.navigation.LauncherScreen
import mg.giga.launcher.security.CodeEntryViewModel
import mg.giga.launcher.security.KeypadScreen
import mg.giga.launcher.settings.LauncherSettings
import mg.giga.launcher.setup.SetupActions
import mg.giga.launcher.setup.SetupScreen
import mg.giga.launcher.storage.StorageActions
import mg.giga.launcher.storage.StorageScreen
import mg.giga.launcher.transfer.TransferActions
import mg.giga.launcher.ui.components.Choice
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
            is LauncherScreen.EditItem, is LauncherScreen.EditHiding -> appContainer.itemEditor.cancel()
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
                        actions = createStorageActions(appContainer, screen),
                        modifier = screenModifier,
                    )
                    is LauncherScreen.Inspect -> InspectedItem(screen.itemId, uiState, appContainer, homeViewModel, screenModifier)
                    is LauncherScreen.Folder -> OpenedFolder(screen.folderId, uiState, appContainer, homeViewModel, screenModifier)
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
                    is LauncherScreen.EditItem -> EditedItem(screen.itemId, uiState.items, settings, appContainer, screenModifier)
                    is LauncherScreen.EditHiding -> EditedHiding(screen.itemId, uiState.items, settings, appContainer, screenModifier)
                    LauncherScreen.ChooseAppToHide -> ChooseAppToHideScreen(
                        items = uiState.items,
                        onChosen = { appContainer.navigator.replaceCurrent(LauncherScreen.EditHiding(it.id)) },
                        onClose = appContainer.navigator::goBack,
                        modifier = screenModifier,
                    )
                    LauncherScreen.Setup -> OpenedSetup(settings, uiState.items, appContainer, screenModifier)
                    LauncherScreen.CreateItem -> CreateItemScreen(
                        ownImages = settings.ownImages,
                        onImagesAdded = { appContainer.ownImageImporter.add(it) {} },
                        onSave = { newItem ->
                            appContainer.customItemMaker.create(newItem)
                                .also { problem -> if (problem == null) appContainer.navigator.goBack() }
                        },
                        onCancel = appContainer.navigator::goBack,
                        modifier = screenModifier,
                    )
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
    onEdit = homeViewModel::editSelectedItem,
    onMove = homeViewModel::startMovingSelectedItem,
    onDrop = homeViewModel::dropSelectedItem,
    onUndoDrop = homeViewModel::undoDrop,
    onCancel = homeViewModel::clearSelection,
    onOpenStorage = {
        homeViewModel.clearSelection()
        appContainer.navigator.open(LauncherScreen.Storage())
    },
    onOpenSetup = {
        homeViewModel.clearSelection()
        appContainer.navigator.open(LauncherScreen.Setup)
    },
    onExit = { appContainer.launcherSwitcher.switchTo(appContainer.settings.value.value?.otherLauncherId) },
)

private fun createStorageActions(appContainer: AppContainer, screen: LauncherScreen.Storage): StorageActions {
    val navigator = appContainer.navigator
    return StorageActions(
        onPickUp = { itemId -> appContainer.storageKeeper.pickUp(itemId, screen.targetSlotIndex) },
        onDrop = appContainer.storageKeeper::drop,
        onEdit = { item ->
            navigator.open(if (item.isHidden) LauncherScreen.EditHiding(item.id) else LauncherScreen.EditItem(item.id))
        },
        onTabChosen = { tab -> navigator.replaceCurrent(screen.copy(tab = tab)) },
        onShowHiddenApps = { navigator.open(LauncherScreen.EnterCode(CodePurpose.ShowHiddenApps)) },
        onHideAnApp = { navigator.open(LauncherScreen.ChooseAppToHide) },
        onCreateItem = { navigator.open(LauncherScreen.CreateItem) },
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
    val messages by appContainer.notificationInbox.messages.collectAsStateWithLifecycle()
    val defaultApps by appContainer.itemCatalog.defaultApps.collectAsStateWithLifecycle()
    InspectScreen(
        item = item,
        message = uiState.message,
        waitingMessages = findMessagesOf(item, messages, defaultApps),
        onMessageOpened = appContainer.notificationInbox::open,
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
private fun OpenedFolder(
    folderId: AppId,
    uiState: HomeUiState,
    appContainer: AppContainer,
    homeViewModel: HomeViewModel,
    modifier: Modifier,
) {
    val folder = uiState.items.findItem(folderId) ?: return CloseMissingItem(appContainer)
    FolderScreen(
        folder = folder,
        contents = uiState.items.findVisibleItems(folder.folderItemIds),
        message = uiState.message,
        actions = FolderActions(
            onEquip = { item ->
                if (!item.needsCode) appContainer.navigator.goHome()
                homeViewModel.equip(item)
            },
            onInspect = { item -> homeViewModel.inspect(item.id) },
            onTakeOut = { item -> appContainer.folderKeeper.takeOut(folderId, item.id) },
            onClose = appContainer.navigator::goBack,
        ),
        modifier = modifier,
    )
}

@Composable
private fun CloseMissingItem(appContainer: AppContainer) {
    LaunchedEffect(Unit) { appContainer.navigator.goBack() }
}

@Composable
private fun EditedItem(
    itemId: AppId,
    items: List<Item>,
    settings: LauncherSettings,
    appContainer: AppContainer,
    modifier: Modifier,
) {
    val item = items.findItem(itemId) ?: return CloseMissingItem(appContainer)
    val editor = appContainer.itemEditor
    val draft by editor.draft.collectAsStateWithLifecycle()
    val defaultApps by appContainer.itemCatalog.defaultApps.collectAsStateWithLifecycle()
    LaunchedEffect(itemId) { editor.start(itemId) }
    val currentDraft = draft?.takeIf { it.itemId == itemId } ?: return
    val hasRole = defaultApps.findRoleOf(itemId) != null
    EditItemScreen(
        item = item,
        draft = currentDraft,
        ownImages = settings.ownImages,
        preferredAppChoices = if (hasRole) findAppChoices(items) else emptyList(),
        actions = EditItemActions(
            onChanged = editor::change,
            onPreferredAppChosen = editor::choosePreferredApp,
            onImagesAdded = { imageAddresses ->
                appContainer.ownImageImporter.add(imageAddresses) { picture -> editor.change { it.copy(picture = picture) } }
            },
            onHide = { appContainer.navigator.replaceCurrent(LauncherScreen.EditHiding(itemId)) },
            onDelete = {
                editor.cancel()
                if (item.isFolder) appContainer.folderKeeper.unpack(itemId) else appContainer.customItemMaker.delete(itemId)
            },
            onSave = editor::save,
            onCancel = editor::cancel,
        ),
        modifier = modifier,
    )
}

private fun findAppChoices(items: List<Item>): List<Choice<AppId>> =
    items.filter { !it.isHidden && it.customAction == null }.sortedBy { it.name.lowercase() }.map { Choice(it.id, it.name) }

@Composable
private fun EditedHiding(
    itemId: AppId,
    items: List<Item>,
    settings: LauncherSettings,
    appContainer: AppContainer,
    modifier: Modifier,
) {
    val item = items.findItem(itemId) ?: return CloseMissingItem(appContainer)
    val editor = appContainer.itemEditor
    val draft by editor.draft.collectAsStateWithLifecycle()
    LaunchedEffect(itemId) {
        editor.start(itemId)
        editor.change { changes -> changes.copy(hiding = changes.hiding ?: createFirstDisguise(item, items)) }
    }
    val currentDraft = draft?.takeIf { it.itemId == itemId } ?: return
    EditHidingScreen(
        item = item,
        draft = currentDraft,
        items = items,
        ownImages = settings.ownImages,
        actions = EditHidingActions(
            onHidingChanged = { hiding -> editor.change { it.copy(hiding = hiding) } },
            onImagesAdded = { appContainer.ownImageImporter.add(it) {} },
            onStopHiding = editor::stopHiding,
            onSave = editor::save,
            onCancel = editor::cancel,
        ),
        modifier = modifier,
    )
}

@Composable
private fun OpenedSetup(
    settings: LauncherSettings,
    items: List<Item>,
    appContainer: AppContainer,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val otherLaunchers = remember {
        appContainer.launcherSwitcher.findOtherLaunchers().map { Choice(it.id, it.name) }
    }
    val defaultApps by appContainer.itemCatalog.defaultApps.collectAsStateWithLifecycle()
    val backup = appContainer.setupBackup
    val transferState by backup.state.collectAsStateWithLifecycle()
    SetupScreen(
        settings = settings,
        otherLaunchers = otherLaunchers,
        items = items,
        defaultApps = defaultApps,
        actions = SetupActions(
            onChanged = appContainer.settings::change,
            onImagesAdded = { imageAddresses ->
                appContainer.ownImageImporter.add(imageAddresses) { picture ->
                    appContainer.settings.change { it.copy(portraitFileName = picture.fileName) }
                }
            },
            onSwitchLauncher = { appContainer.launcherSwitcher.switchTo(settings.otherLauncherId) },
            onChooseHomeApp = appContainer.homeAppChooser::open,
            onAllowMessages = { openNotificationAccess(context) },
            onChangeCode = { appContainer.navigator.open(LauncherScreen.EnterCode(CodePurpose.ChangeCode)) },
            onClose = appContainer.navigator::goHome,
        ),
        transferActions = TransferActions(
            state = transferState,
            onExport = backup::exportTo,
            onFileOpened = backup::openFile,
            onImport = backup::useWaitingSetup,
            onForgetImport = backup::forgetWaitingSetup,
            onReset = backup::resetEverything,
        ),
        modifier = modifier,
    )
}

private val LauncherSettings.ownImages: List<ItemPicture.OwnImage>
    get() = ownImageFileNames.map(ItemPicture::OwnImage)
