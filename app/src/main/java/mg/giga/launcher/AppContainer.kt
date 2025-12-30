package mg.giga.launcher

import android.content.Context
import android.os.SystemClock
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import mg.giga.launcher.apps.DefaultAppFinder
import mg.giga.launcher.apps.HomeIntentLauncherSwitcher
import mg.giga.launcher.apps.IntentAppOpener
import mg.giga.launcher.apps.LauncherSwitcher
import mg.giga.launcher.apps.PackageManagerAppCatalog
import mg.giga.launcher.apps.PackageManagerAppIconLoader
import mg.giga.launcher.apps.findCategoryTitle
import mg.giga.launcher.battery.BroadcastBatteryMonitor
import mg.giga.launcher.custom.CustomItemMaker
import mg.giga.launcher.editing.ItemEditor
import mg.giga.launcher.folders.FolderKeeper
import mg.giga.launcher.home.HomeAppChooser
import mg.giga.launcher.home.HomeViewModel
import mg.giga.launcher.home.SettingsHomeAppChooser
import mg.giga.launcher.icons.OldTelevisionEffect
import mg.giga.launcher.inventory.DataStoreInventoryRepository
import mg.giga.launcher.items.BrowserLinkOpener
import mg.giga.launcher.items.ClockTimerStarter
import mg.giga.launcher.items.ItemOpener
import mg.giga.launcher.messages.NotificationInbox
import mg.giga.launcher.navigation.ScreenNavigator
import mg.giga.launcher.pictures.CachedItemPictureLoader
import mg.giga.launcher.pictures.FileOwnImageStore
import mg.giga.launcher.pictures.ItemPictureLoader
import mg.giga.launcher.pictures.OwnImageImporter
import mg.giga.launcher.pictures.StoredItemPictureLoader
import mg.giga.launcher.security.AttemptLimiter
import mg.giga.launcher.security.CodeEntryViewModel
import mg.giga.launcher.security.CodeProtector
import mg.giga.launcher.settings.DataStoreSettingsRepository
import mg.giga.launcher.state.ItemCatalog
import mg.giga.launcher.state.ItemLauncher
import mg.giga.launcher.state.MessageBoard
import mg.giga.launcher.state.SavedState
import mg.giga.launcher.state.StartingInventory
import mg.giga.launcher.storage.StorageKeeper
import mg.giga.launcher.transfer.SettingsTransfer
import mg.giga.launcher.transfer.SetupBackup

class AppContainer(private val applicationContext: Context) {
    private val packageManager = applicationContext.packageManager
    private val launcherScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val dataStore = PreferenceDataStoreFactory.create {
        applicationContext.preferencesDataStoreFile("launcher")
    }

    private val appCatalog = PackageManagerAppCatalog(packageManager, applicationContext.packageName) { applicationInfo ->
        findCategoryTitle(applicationContext, applicationInfo)
    }
    private val defaultAppFinder = DefaultAppFinder(packageManager)
    private val settingsRepository = DataStoreSettingsRepository(dataStore)
    private val inventoryRepository = DataStoreInventoryRepository(dataStore)
    private val startingInventory = StartingInventory(inventoryRepository, appCatalog, defaultAppFinder, Dispatchers.IO)
    private val ownImageStore = FileOwnImageStore(File(applicationContext.filesDir, "own-images"), OldTelevisionEffect)

    val settings = SavedState(launcherScope, settingsRepository::load, settingsRepository::save)
    val inventory = SavedState(launcherScope, startingInventory::load, inventoryRepository::save)
    val navigator = ScreenNavigator()
    val messageBoard = MessageBoard()
    val itemCatalog = ItemCatalog(appCatalog, defaultAppFinder, settings.value, launcherScope, Dispatchers.IO)
    val itemPictureLoader: ItemPictureLoader = CachedItemPictureLoader(
        StoredItemPictureLoader(PackageManagerAppIconLoader(packageManager, OldTelevisionEffect), ownImageStore),
    )
    val homeAppChooser: HomeAppChooser = SettingsHomeAppChooser(applicationContext)
    val launcherSwitcher: LauncherSwitcher = HomeIntentLauncherSwitcher(applicationContext, homeAppChooser)
    val storageKeeper = StorageKeeper(inventory, navigator)
    val itemEditor = ItemEditor(settings, inventory, itemCatalog, navigator)
    val ownImageImporter = OwnImageImporter(
        applicationContext.contentResolver, ownImageStore, settings, launcherScope, Dispatchers.IO,
    )
    val notificationInbox = NotificationInbox()
    val customItemMaker = CustomItemMaker(settings, inventory)
    val folderKeeper = FolderKeeper(settings, inventory)
    val setupBackup = SetupBackup(
        contentResolver = applicationContext.contentResolver,
        settingsTransfer = SettingsTransfer(ownImageStore),
        ownImageStore = ownImageStore,
        settings = settings,
        inventory = inventory,
        startingInventory = startingInventory,
        coroutineScope = launcherScope,
        backgroundDispatcher = Dispatchers.IO,
    )

    private val itemLauncher = ItemLauncher(
        itemOpener = ItemOpener(
            appOpener = IntentAppOpener(applicationContext),
            linkOpener = BrowserLinkOpener(applicationContext),
            timerStarter = ClockTimerStarter(applicationContext),
        ),
        defaultApps = itemCatalog.defaultApps,
        messageBoard = messageBoard,
        navigator = navigator,
    )
    private val attemptLimiter = AttemptLimiter(readClockMillis = SystemClock::elapsedRealtime)

    val viewModelFactory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            HomeViewModel(
                itemCatalog = itemCatalog,
                inventory = inventory,
                settings = settings,
                itemLauncher = itemLauncher,
                messageBoard = messageBoard,
                batteryMonitor = BroadcastBatteryMonitor(applicationContext),
                navigator = navigator,
                folderKeeper = folderKeeper,
                messageInbox = notificationInbox,
            )
        }
        initializer {
            CodeEntryViewModel(settings, itemCatalog, itemLauncher, navigator, CodeProtector(), attemptLimiter)
        }
    }
}
