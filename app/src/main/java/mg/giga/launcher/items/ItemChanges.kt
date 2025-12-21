package mg.giga.launcher.items

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import mg.giga.launcher.apps.AppId

@Serializable
data class ItemChanges(
    val name: String? = null,
    val description: String? = null,
    val picture: ItemPicture? = null,
    val asksForCode: Boolean = false,
    val hiding: Hiding? = null,
)

@Serializable
sealed interface Hiding {
    @Serializable
    @SerialName("code")
    data class BehindCode(val disguise: Disguise) : Hiding

    @Serializable
    @SerialName("combination")
    data class BehindCombination(val firstItemId: AppId, val secondItemId: AppId) : Hiding
}

@Serializable
data class Disguise(
    val name: String,
    val description: String,
    val picture: ItemPicture,
    val imitatedAppId: AppId? = null,
)
