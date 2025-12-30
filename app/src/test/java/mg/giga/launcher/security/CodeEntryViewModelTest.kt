package mg.giga.launcher.security

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import mg.giga.launcher.navigation.CodePurpose
import mg.giga.launcher.navigation.LauncherScreen
import mg.giga.launcher.navigation.StorageTab
import mg.giga.launcher.settings.LauncherSettings
import mg.giga.launcher.state.LauncherFixture
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CodeEntryViewModelTest {
    private val codeProtector = CodeProtector(hashingRounds = 10)
    private lateinit var launcher: LauncherFixture
    private lateinit var viewModel: CodeEntryViewModel

    @Before
    fun startWithCode() {
        launcher = LauncherFixture(startingSettings = LauncherSettings(protectedCode = codeProtector.protect("2741")))
        Dispatchers.setMain(launcher.testDispatcher)
        launcher.lock(launcher.maps)
        viewModel = CodeEntryViewModel(
            settings = launcher.settings,
            itemCatalog = launcher.itemCatalog,
            itemLauncher = launcher.itemLauncher,
            navigator = launcher.navigator,
            codeProtector = codeProtector,
            attemptLimiter = AttemptLimiter(attemptsBeforePause = 2) { 0 },
            backgroundDispatcher = launcher.testDispatcher,
        )
    }

    @After
    fun restoreDispatcher() = Dispatchers.resetMain()

    @Test
    fun `the right code opens the item and goes home`() {
        openKeypad(CodePurpose.OpenItem(launcher.maps))

        enter("2741")

        assertEquals(listOf(launcher.maps), launcher.openedApps)
        assertEquals(LauncherScreen.Home, launcher.navigator.openScreens.value.last())
    }

    @Test
    fun `wrong codes open nothing and start a pause`() {
        openKeypad(CodePurpose.OpenItem(launcher.maps))

        enter("1111")
        enter("2222")
        enter("2741")

        assertEquals("Too many tries. Wait 30 seconds.", viewModel.state.value.message)
        assertTrue(launcher.openedApps.isEmpty())
    }

    @Test
    fun `a first code is asked twice`() {
        launcher.settings.change { it.copy(protectedCode = null) }
        openKeypad(CodePurpose.OpenItem(launcher.maps))

        enter("1234")
        enter("4321")
        assertNull(launcher.settings.value.value?.protectedCode)

        enter("1234")
        enter("1234")
        assertTrue(codeProtector.isCorrect("1234", checkNotNull(launcher.settings.value.value?.protectedCode)))
    }

    @Test
    fun `the code shows hidden apps on top of home`() {
        launcher.navigator.open(LauncherScreen.Storage(tab = StorageTab.Hidden))
        openKeypad(CodePurpose.ShowHiddenApps)

        enter("2741")

        val visibleHiddenApps = LauncherScreen.Storage(tab = StorageTab.Hidden, areHiddenAppsVisible = true)
        assertEquals(listOf(LauncherScreen.Home, visibleHiddenApps), launcher.navigator.openScreens.value)
        launcher.navigator.closePrivateScreens()
        assertEquals(listOf(LauncherScreen.Home), launcher.navigator.openScreens.value)
    }

    @Test
    fun `changing the code needs the old one`() {
        openKeypad(CodePurpose.ChangeCode)

        enter("2741")
        enter("9999")
        enter("9999")

        assertTrue(codeProtector.isCorrect("9999", checkNotNull(launcher.settings.value.value?.protectedCode)))
        assertEquals(LauncherScreen.Home, launcher.navigator.openScreens.value.last())
    }

    private fun openKeypad(purpose: CodePurpose) {
        launcher.navigator.open(LauncherScreen.EnterCode(purpose))
        viewModel.start(purpose)
    }

    private fun enter(code: String) = code.forEach { digit -> viewModel.enterDigit(digit.digitToInt()) }
}
