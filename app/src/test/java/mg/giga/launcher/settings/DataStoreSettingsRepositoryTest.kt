package mg.giga.launcher.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import java.io.File
import kotlinx.coroutines.test.runTest
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.AppRole
import mg.giga.launcher.combos.Combo
import mg.giga.launcher.items.CustomAction
import mg.giga.launcher.items.CustomItem
import mg.giga.launcher.items.Disguise
import mg.giga.launcher.items.Hiding
import mg.giga.launcher.items.ItemChanges
import mg.giga.launcher.items.ItemPicture
import mg.giga.launcher.security.ProtectedCode
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreSettingsRepositoryTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val dataStore by lazy {
        PreferenceDataStoreFactory.create { File(temporaryFolder.root, "settings.preferences_pb") }
    }
    private val repository by lazy { DataStoreSettingsRepository(dataStore) }
    private val maps = AppId("maps")
    private val calculator = AppId("calculator")

    @Test
    fun `first start uses the default settings`() = runTest {
        assertEquals(LauncherSettings(), repository.load())
    }

    @Test
    fun `every kind of setting survives a restart`() = runTest {
        val disguise = Disguise("Calculator", "Adds things up.", ItemPicture.AppIcon(calculator), calculator)
        val settings = LauncherSettings(
            ownerName = "Giga",
            layout = HomeLayout.Stacked,
            colors = ColorTheme.RustChapel.colors,
            itemChanges = mapOf(
                maps to ItemChanges(hiding = Hiding.BehindCode(disguise)),
                calculator to ItemChanges(name = "Sums", picture = ItemPicture.OwnImage("picture.png")),
            ),
            customItems = listOf(CustomItem(AppId("note"), "Diary", "", null, CustomAction.ReadNote("Buy milk"))),
            combos = listOf(Combo(maps, calculator, listOf(maps))),
            preferredApps = mapOf(AppRole.Messages to maps),
            protectedCode = ProtectedCode(salt = listOf(1), hash = listOf(2)),
        )

        repository.save(settings)

        assertEquals(settings, repository.load())
    }

    @Test
    fun `damaged settings fall back to the defaults`() = runTest {
        dataStore.edit { it[stringPreferencesKey("launcher_settings")] = "{ broken" }

        assertEquals(LauncherSettings(), repository.load())
    }

    @Test
    fun `an item without changes takes no space`() {
        val changedSettings = LauncherSettings().withItemChanges(maps, ItemChanges(name = "Map"))

        assertEquals(LauncherSettings(), changedSettings.withItemChanges(maps, ItemChanges()))
    }
}
