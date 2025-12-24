package mg.giga.launcher

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import mg.giga.launcher.apps.AppIconLoader
import mg.giga.launcher.apps.DefaultAppFinder
import mg.giga.launcher.apps.HomeIntentLauncherSwitcher
import mg.giga.launcher.apps.IntentAppOpener
import mg.giga.launcher.apps.LauncherSwitcher
import mg.giga.launcher.apps.PackageManagerAppCatalog
import mg.giga.launcher.apps.PackageManagerAppIconLoader
import mg.giga.launcher.battery.BroadcastBatteryMonitor
import mg.giga.launcher.home.HomeViewModel
import mg.giga.launcher.home.SettingsHomeAppChooser
import mg.giga.launcher.icons.OldTelevisionEffect
import mg.giga.launcher.inventory.DataStoreInventoryRepository

private val Context.launcherDataStore by preferencesDataStore(name = "launcher")

class AppContainer(private val applicationContext: Context) {
    private val packageManager = applicationContext.packageManager

    val appIconLoader: AppIconLoader = PackageManagerAppIconLoader(packageManager, OldTelevisionEffect)
    private val homeAppChooser = SettingsHomeAppChooser(applicationContext)
    val launcherSwitcher: LauncherSwitcher = HomeIntentLauncherSwitcher(applicationContext, homeAppChooser)

    val homeViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            HomeViewModel(
                appCatalog = PackageManagerAppCatalog(packageManager, applicationContext.packageName),
                starterAppFinder = DefaultAppFinder(packageManager),
                appOpener = IntentAppOpener(applicationContext),
                inventoryRepository = DataStoreInventoryRepository(applicationContext.launcherDataStore),
                batteryMonitor = BroadcastBatteryMonitor(applicationContext),
            )
        }
    }
}
