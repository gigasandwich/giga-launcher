package mg.giga.launcher.apps

import org.junit.Assert.assertEquals
import org.junit.Test

class InstalledAppTest {
    @Test
    fun `sorting ignores capitals and accents`() {
        val sortedApps = appsNamed("Files", "calendar", "Écran", "Books").sortedByName()

        assertEquals(listOf("Books", "calendar", "Écran", "Files"), sortedApps.map { it.name })
    }

    @Test
    fun `searching finds any part of the name`() {
        val apps = appsNamed("Google Maps", "Messages", "Camera")

        assertEquals(listOf("Google Maps"), apps.matching("  MAPS ").map { it.name })
        assertEquals(emptyList<InstalledApp>(), apps.matching("bank"))
    }

    @Test
    fun `an empty search shows every app`() {
        val apps = appsNamed("Maps", "Camera")

        assertEquals(apps, apps.matching(" "))
    }

    private fun appsNamed(vararg names: String) =
        names.map { name -> InstalledApp(id = AppId("$name/Main"), name = name) }
}
