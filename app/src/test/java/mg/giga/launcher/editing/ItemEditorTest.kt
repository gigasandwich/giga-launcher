package mg.giga.launcher.editing

import mg.giga.launcher.apps.AppRole
import mg.giga.launcher.items.findItem
import mg.giga.launcher.navigation.CodePurpose
import mg.giga.launcher.navigation.LauncherScreen
import mg.giga.launcher.security.ProtectedCode
import mg.giga.launcher.state.LauncherFixture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemEditorTest {
    private val launcher = LauncherFixture()
    private val editor = ItemEditor(launcher.settings, launcher.itemCatalog, launcher.navigator)
    private val maps get() = checkNotNull(launcher.itemCatalog.items.value.findItem(launcher.maps))

    @Test
    fun `a new name is only used once it is saved`() {
        editor.start(launcher.maps)
        editor.change { it.copy(name = " Old map ") }
        assertEquals("Maps", maps.name)

        editor.save()

        assertEquals("Old map", maps.name)
        assertNull(editor.draft.value)
    }

    @Test
    fun `an empty name brings the normal one back`() {
        editor.start(launcher.maps)
        editor.change { it.copy(name = "  ") }

        editor.save()

        assertEquals("Maps", maps.name)
    }

    @Test
    fun `the first locked item asks to choose a code and keeps the changes`() {
        editor.start(launcher.maps)
        editor.change { it.copy(asksForCode = true) }

        editor.save()

        val expectedScreen = LauncherScreen.EnterCode(CodePurpose.ChooseFirstCode)
        assertEquals(expectedScreen, launcher.navigator.openScreens.value.last())
        assertFalse(maps.needsCode)
        assertEquals(true, editor.draft.value?.changes?.asksForCode)

        chooseCode()
        editor.save()
        assertTrue(maps.needsCode)
    }

    @Test
    fun `the phone item can open another app`() {
        editor.start(launcher.phone)
        editor.choosePreferredApp(launcher.camera)

        editor.save()

        assertEquals(mapOf(AppRole.Phone to launcher.camera), launcher.settings.value.value?.preferredApps)
    }

    private fun chooseCode() =
        launcher.settings.change { it.copy(protectedCode = ProtectedCode(salt = listOf(1), hash = listOf(2))) }
}
