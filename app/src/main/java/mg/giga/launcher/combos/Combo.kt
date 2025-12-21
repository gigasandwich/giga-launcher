package mg.giga.launcher.combos

import kotlinx.serialization.Serializable
import mg.giga.launcher.apps.AppId

@Serializable
data class Combo(val firstItemId: AppId, val secondItemId: AppId, val openedItemIds: List<AppId>)

data class ItemPair(val firstItemId: AppId, val secondItemId: AppId) {
    fun matches(otherPair: ItemPair): Boolean =
        setOf(firstItemId, secondItemId) == setOf(otherPair.firstItemId, otherPair.secondItemId)
}
