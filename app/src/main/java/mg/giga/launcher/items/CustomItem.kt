package mg.giga.launcher.items

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import mg.giga.launcher.apps.AppId

@Serializable
data class CustomItem(
    val id: AppId,
    val name: String,
    val description: String,
    val picture: ItemPicture?,
    val action: CustomAction,
)

@Serializable
sealed interface CustomAction {
    @Serializable
    @SerialName("link")
    data class OpenLink(val address: String) : CustomAction

    @Serializable
    @SerialName("note")
    data class ReadNote(val text: String) : CustomAction

    @Serializable
    @SerialName("timer")
    data class StartTimer(val minutes: Int) : CustomAction

    @Serializable
    @SerialName("folder")
    data class OpenFolder(val itemIds: List<AppId>) : CustomAction
}
