package mg.giga.launcher.items

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import mg.giga.launcher.apps.AppId

@Serializable
sealed interface ItemPicture {
    @Serializable
    @SerialName("app icon")
    data class AppIcon(val appId: AppId) : ItemPicture

    @Serializable
    @SerialName("own image")
    data class OwnImage(val fileName: String) : ItemPicture

    @Serializable
    @SerialName("paper folder")
    data class PaperFolder(val itemPictures: List<ItemPicture>) : ItemPicture
}
