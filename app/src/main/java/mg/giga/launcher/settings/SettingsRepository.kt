package mg.giga.launcher.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

interface SettingsRepository {
    suspend fun load(): LauncherSettings
    suspend fun save(settings: LauncherSettings)
}

val SettingsJson = Json {
    ignoreUnknownKeys = true
    allowStructuredMapKeys = true
}

class DataStoreSettingsRepository(private val dataStore: DataStore<Preferences>) : SettingsRepository {
    private val settingsKey = stringPreferencesKey("launcher_settings")

    override suspend fun load(): LauncherSettings {
        val savedText = dataStore.data.first()[settingsKey] ?: return LauncherSettings()
        return try {
            SettingsJson.decodeFromString<LauncherSettings>(savedText)
        } catch (_: SerializationException) {
            LauncherSettings()
        }
    }

    override suspend fun save(settings: LauncherSettings) {
        dataStore.edit { preferences ->
            preferences[settingsKey] = SettingsJson.encodeToString(LauncherSettings.serializer(), settings)
        }
    }
}
