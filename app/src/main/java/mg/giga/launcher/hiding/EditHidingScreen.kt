package mg.giga.launcher.hiding

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mg.giga.launcher.editing.ItemDraft
import mg.giga.launcher.editing.PictureAndName
import mg.giga.launcher.editing.PictureChoice
import mg.giga.launcher.editing.PictureStrip
import mg.giga.launcher.editing.SaveOrCancel
import mg.giga.launcher.editing.disguiseAs
import mg.giga.launcher.items.Disguise
import mg.giga.launcher.items.Hiding
import mg.giga.launcher.items.Item
import mg.giga.launcher.items.ItemPicture
import mg.giga.launcher.ui.components.Choice
import mg.giga.launcher.ui.components.ChoiceButtons
import mg.giga.launcher.ui.components.ChoiceField
import mg.giga.launcher.ui.components.LauncherTextField
import mg.giga.launcher.ui.components.MetalButton
import mg.giga.launcher.ui.components.ScreenFrame
import mg.giga.launcher.ui.theme.LocalPalette

private enum class HidingWay(val label: String) { Code("Code"), Combination("Combine two items") }

data class EditHidingActions(
    val onHidingChanged: (Hiding) -> Unit,
    val onImagesAdded: (List<Uri>) -> Unit,
    val onStopHiding: () -> Unit,
    val onSave: () -> Unit,
    val onCancel: () -> Unit,
)

@Composable
fun EditHidingScreen(
    item: Item,
    draft: ItemDraft,
    items: List<Item>,
    ownImages: List<ItemPicture.OwnImage>,
    actions: EditHidingActions,
    modifier: Modifier = Modifier,
) {
    val possibleItems = items.filter { it.id != item.id && !it.isHidden && !it.isFolder }.sortedBy { it.name.lowercase() }
    val hiding = draft.changes.hiding
    val way = if (hiding is Hiding.BehindCombination) HidingWay.Combination else HidingWay.Code

    ScreenFrame(title = "Hide ${item.realName}", modifier = modifier) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(text = "How you open it")
            ChoiceButtons(HidingWay.entries.map { Choice(it, it.label) }, way) { chosenWay ->
                createHiding(chosenWay, possibleItems)?.let(actions.onHidingChanged)
            }
            when (hiding) {
                is Hiding.BehindCode -> DisguiseFields(
                    disguise = hiding.disguise,
                    possibleItems = possibleItems,
                    ownImages = ownImages,
                    onChanged = { actions.onHidingChanged(Hiding.BehindCode(it)) },
                    onImagesAdded = actions.onImagesAdded,
                )
                is Hiding.BehindCombination -> CombinationFields(hiding, possibleItems, actions.onHidingChanged)
                null -> Unit
            }
        }
        SaveOrCancel(draft.message, actions.onSave, actions.onCancel)
        if (item.isHidden) MetalButton("Stop hiding it", actions.onStopHiding, Modifier.fillMaxWidth())
    }
}

fun createFirstDisguise(hiddenItem: Item, items: List<Item>): Hiding? {
    val possibleItems = items.filter { it.id != hiddenItem.id && !it.isHidden && it.customAction == null }
    val everydayItem = possibleItems.firstOrNull { it.name.contains("calculator", ignoreCase = true) }
    return (everydayItem ?: possibleItems.firstOrNull())?.let { Hiding.BehindCode(disguiseAs(it)) }
}

private fun createHiding(way: HidingWay, possibleItems: List<Item>): Hiding? = when (way) {
    HidingWay.Code -> possibleItems.firstOrNull()?.let { Hiding.BehindCode(disguiseAs(it)) }
    HidingWay.Combination -> if (possibleItems.size < 2) null else {
        Hiding.BehindCombination(possibleItems[0].id, possibleItems[1].id)
    }
}

@Composable
private fun DisguiseFields(
    disguise: Disguise,
    possibleItems: List<Item>,
    ownImages: List<ItemPicture.OwnImage>,
    onChanged: (Disguise) -> Unit,
    onImagesAdded: (List<Uri>) -> Unit,
) {
    val ownChoices = ownImages.mapIndexed { index, picture -> PictureChoice(picture, "Your image ${index + 1}") }
    val appChoices = possibleItems.map { PictureChoice(it.picture, it.name) }

    Text(text = "Inspect it, turn it around and enter the code.")
    PictureAndName(disguise.picture, disguise.name, "Fake name") { onChanged(disguise.copy(name = it)) }
    Text(text = "Looks like")
    PictureStrip(
        choices = appChoices + ownChoices,
        selectedPicture = disguise.picture,
        onChosen = { choice ->
            val imitatedItem = possibleItems.firstOrNull { it.picture == choice.picture }
            onChanged(imitatedItem?.let(::disguiseAs) ?: disguise.copy(picture = choice.picture, imitatedAppId = null))
        },
        onImagesAdded = onImagesAdded,
    )
    Text(text = "Fake description")
    LauncherTextField(
        value = disguise.description,
        onValueChange = { onChanged(disguise.copy(description = it)) },
        label = "Fake description",
        isSingleLine = false,
    )
    val imitatedName = possibleItems.firstOrNull { it.id == disguise.imitatedAppId }?.name
    Text(
        text = if (imitatedName == null) "Equip just says \"Nothing happens.\"" else "Equip opens $imitatedName, so nobody notices.",
        color = LocalPalette.current.secondaryText,
    )
}

@Composable
private fun CombinationFields(
    combination: Hiding.BehindCombination,
    possibleItems: List<Item>,
    onChanged: (Hiding) -> Unit,
) {
    val itemChoices = possibleItems.map { Choice(it.id, it.name) }
    Text(text = "It stays out of sight until you combine these.")
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ChoiceField(
            label = "First item",
            choices = itemChoices,
            selectedValue = combination.firstItemId,
            onChosen = { onChanged(combination.copy(firstItemId = it)) },
            modifier = Modifier.weight(1f),
        )
        Text(text = "+")
        ChoiceField(
            label = "Second item",
            choices = itemChoices,
            selectedValue = combination.secondItemId,
            onChosen = { onChanged(combination.copy(secondItemId = it)) },
            modifier = Modifier.weight(1f),
        )
    }
}
