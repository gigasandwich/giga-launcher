package mg.giga.launcher.navigation

import mg.giga.launcher.apps.AppId
import org.junit.Assert.assertEquals
import org.junit.Test

class ScreenNavigatorTest {
    private val navigator = ScreenNavigator()
    private val storage = LauncherScreen.Storage()
    private val storageForSlot = LauncherScreen.Storage(targetSlotIndex = 3)

    @Test
    fun `going back never closes the home screen`() {
        navigator.open(storage)

        repeat(3) { navigator.goBack() }

        assertEquals(listOf(LauncherScreen.Home), navigator.openScreens.value)
    }

    @Test
    fun `replacing keeps home underneath`() {
        navigator.replaceCurrent(storage)
        navigator.replaceCurrent(storageForSlot)

        assertEquals(listOf(LauncherScreen.Home, storageForSlot), navigator.openScreens.value)
    }

    @Test
    fun `going home closes everything else`() {
        navigator.open(storage)
        navigator.open(storageForSlot)

        navigator.goHome()

        assertEquals(listOf(LauncherScreen.Home), navigator.openScreens.value)
    }

    @Test
    fun `hidden apps ask for the code again even under another screen`() {
        val lockedStorage = LauncherScreen.Storage(tab = StorageTab.Hidden)
        val editing = LauncherScreen.EditHiding(AppId("radio"))
        navigator.open(lockedStorage.copy(areHiddenAppsVisible = true))
        navigator.open(editing)

        navigator.closeHiddenApps()

        assertEquals(listOf(LauncherScreen.Home, lockedStorage, editing), navigator.openScreens.value)
    }
}
