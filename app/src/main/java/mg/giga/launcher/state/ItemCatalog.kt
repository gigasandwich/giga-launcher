package mg.giga.launcher.state

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mg.giga.launcher.apps.AppCatalog
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.AppRole
import mg.giga.launcher.apps.DefaultApps
import mg.giga.launcher.apps.InstalledApp
import mg.giga.launcher.apps.RoleAppFinder
import mg.giga.launcher.items.Item
import mg.giga.launcher.items.createItems
import mg.giga.launcher.settings.LauncherSettings

class ItemCatalog(
    private val appCatalog: AppCatalog,
    private val roleAppFinder: RoleAppFinder,
    settings: StateFlow<LauncherSettings?>,
    private val coroutineScope: CoroutineScope,
    private val backgroundDispatcher: CoroutineDispatcher,
) {
    private data class PhoneApps(val installedApps: List<InstalledApp>, val roleApps: Map<AppRole, AppId>)

    private val phoneApps = MutableStateFlow(PhoneApps(emptyList(), emptyMap()))

    val items: StateFlow<List<Item>> = combine(phoneApps, settings.filterNotNull()) { apps, currentSettings ->
        createItems(apps.installedApps, currentSettings)
    }.stateIn(coroutineScope, SharingStarted.Eagerly, emptyList())

    val defaultApps: StateFlow<DefaultApps> = combine(phoneApps, settings.filterNotNull()) { apps, currentSettings ->
        DefaultApps(phoneDefaults = apps.roleApps, userChoices = currentSettings.preferredApps)
    }.stateIn(coroutineScope, SharingStarted.Eagerly, DefaultApps())

    fun refresh() {
        coroutineScope.launch {
            phoneApps.value = withContext(backgroundDispatcher) {
                val installedApps = appCatalog.findInstalledApps()
                PhoneApps(installedApps, roleAppFinder.findRoleApps(installedApps))
            }
        }
    }
}
