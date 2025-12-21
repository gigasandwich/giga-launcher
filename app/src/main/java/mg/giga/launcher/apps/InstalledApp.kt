package mg.giga.launcher.apps

import java.text.Collator
import kotlinx.serialization.Serializable

@Serializable
@JvmInline
value class AppId(val value: String)

data class InstalledApp(val id: AppId, val name: String, val category: String? = null)

fun List<InstalledApp>.sortedByName(): List<InstalledApp> {
    val languageAwareCollator = Collator.getInstance()
    return sortedWith { firstApp, secondApp ->
        languageAwareCollator.compare(firstApp.name, secondApp.name)
    }
}

fun List<InstalledApp>.matching(searchText: String): List<InstalledApp> {
    val trimmedSearchText = searchText.trim()
    return filter { it.name.contains(trimmedSearchText, ignoreCase = true) }
}
