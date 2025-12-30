package mg.giga.launcher.navigation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ScreenNavigator {
    private val mutableOpenScreens = MutableStateFlow<List<LauncherScreen>>(listOf(LauncherScreen.Home))
    val openScreens: StateFlow<List<LauncherScreen>> = mutableOpenScreens.asStateFlow()

    fun open(screen: LauncherScreen) = mutableOpenScreens.update { screens ->
        if (screens.last() == screen) screens else screens + screen
    }

    fun replaceCurrent(screen: LauncherScreen) = mutableOpenScreens.update { screens ->
        if (screens.size > 1) screens.dropLast(1) + screen else screens + screen
    }

    fun goBack() = mutableOpenScreens.update { screens -> if (screens.size > 1) screens.dropLast(1) else screens }

    fun goHome() = mutableOpenScreens.update { it.take(1) }

    fun closePrivateScreens() = mutableOpenScreens.update { openScreens ->
        val screens = openScreens.filterNot { it is LauncherScreen.Folder }
        val currentScreen = screens.last()
        if (currentScreen is LauncherScreen.Storage && currentScreen.areHiddenAppsVisible) {
            screens.take(1)
        } else {
            screens.map { if (it is LauncherScreen.Storage) it.copy(areHiddenAppsVisible = false) else it }
        }
    }
}
