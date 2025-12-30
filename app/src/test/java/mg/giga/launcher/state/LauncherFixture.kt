package mg.giga.launcher.state

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import mg.giga.launcher.apps.AppCatalog
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.AppRole
import mg.giga.launcher.apps.InstalledApp
import mg.giga.launcher.battery.BatteryMonitor
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.items.Disguise
import mg.giga.launcher.items.Hiding
import mg.giga.launcher.items.ItemChanges
import mg.giga.launcher.items.ItemOpener
import mg.giga.launcher.items.ItemPicture
import mg.giga.launcher.navigation.ScreenNavigator
import mg.giga.launcher.settings.LauncherSettings

@OptIn(ExperimentalCoroutinesApi::class)
class LauncherFixture(
    startingInventory: Inventory = Inventory(),
    startingSettings: LauncherSettings = LauncherSettings(),
) {
    val phone = AppId("phone")
    val camera = AppId("camera")
    val maps = AppId("maps")

    val testDispatcher = UnconfinedTestDispatcher()
    private val scope = CoroutineScope(testDispatcher)
    val openedApps = mutableListOf<AppId>()
    val uninstalledApps = mutableSetOf<AppId>()
    val battery = MutableStateFlow<Int?>(80)
    var savedInventory: Inventory? = null
        private set

    val settings = SavedState(scope, { startingSettings }, {})
    val inventory = SavedState(scope, { startingInventory }, { savedInventory = it })
    val navigator = ScreenNavigator()
    val messageBoard = MessageBoard()
    val batteryMonitor = object : BatteryMonitor {
        override val batteryPercentage = battery
    }
    val itemCatalog = ItemCatalog(
        appCatalog = object : AppCatalog {
            override fun findInstalledApps() =
                listOf(InstalledApp(camera, "Camera"), InstalledApp(maps, "Maps"), InstalledApp(phone, "Phone"))
        },
        roleAppFinder = { mapOf(AppRole.Phone to phone) },
        settings = settings.value,
        coroutineScope = scope,
        backgroundDispatcher = testDispatcher,
    ).also { it.refresh() }
    val itemLauncher = ItemLauncher(
        itemOpener = ItemOpener(
            appOpener = { appId -> (appId !in uninstalledApps).also { isOpened -> if (isOpened) openedApps += appId } },
            linkOpener = { true },
            timerStarter = { _, _ -> true },
        ),
        defaultApps = itemCatalog.defaultApps,
        messageBoard = messageBoard,
        navigator = navigator,
    )

    fun lock(itemId: AppId) = settings.change { it.withItemChanges(itemId, ItemChanges(asksForCode = true)) }

    fun disguise(itemId: AppId, imitatedAppId: AppId?) {
        val disguise = Disguise("Calculator", "Adds things up.", ItemPicture.AppIcon(maps), imitatedAppId)
        settings.change { it.withItemChanges(itemId, ItemChanges(hiding = Hiding.BehindCode(disguise))) }
    }
}
