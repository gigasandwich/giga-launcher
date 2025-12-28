package mg.giga.launcher.editing

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.items.Item
import mg.giga.launcher.items.ItemChanges
import mg.giga.launcher.items.ItemPicture
import mg.giga.launcher.ui.components.Choice
import mg.giga.launcher.ui.components.ChoiceField
import mg.giga.launcher.ui.components.LauncherTextField
import mg.giga.launcher.ui.components.MetalButton
import mg.giga.launcher.ui.components.ScreenFrame

const val MAXIMUM_NAME_LENGTH = 20

data class EditItemActions(
    val onChanged: ((ItemChanges) -> ItemChanges) -> Unit,
    val onPreferredAppChosen: (AppId) -> Unit,
    val onImagesAdded: (List<Uri>) -> Unit,
    val onHide: () -> Unit,
    val onDelete: () -> Unit,
    val onSave: () -> Unit,
    val onCancel: () -> Unit,
)

@Composable
fun EditItemScreen(
    item: Item,
    draft: ItemDraft,
    ownImages: List<ItemPicture.OwnImage>,
    preferredAppChoices: List<Choice<AppId>>,
    actions: EditItemActions,
    modifier: Modifier = Modifier,
) {
    val changes = draft.changes
    ScreenFrame(title = "Edit", modifier = modifier) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(text = "Name")
            LauncherTextField(
                value = changes.name ?: item.realName,
                onValueChange = { name -> actions.onChanged { it.copy(name = name) } },
                label = "Name",
                maximumLength = MAXIMUM_NAME_LENGTH,
            )
            Text(text = "Picture. The normal icon comes first.")
            PictureStrip(
                choices = findPictureChoices(item, ownImages),
                selectedPicture = changes.picture ?: item.realPicture,
                onChosen = { choice ->
                    val isNormalIcon = choice.picture == ItemPicture.AppIcon(item.id)
                    actions.onChanged { it.copy(picture = choice.picture.takeUnless { isNormalIcon }) }
                },
                onImagesAdded = actions.onImagesAdded,
            )
            Text(text = "Description")
            LauncherTextField(
                value = changes.description ?: item.description,
                onValueChange = { description -> actions.onChanged { it.copy(description = description) } },
                label = "Description",
                isSingleLine = false,
            )
            if (preferredAppChoices.isNotEmpty()) {
                Text(text = "Opens")
                ChoiceField("App to open", preferredAppChoices, draft.preferredAppId, actions.onPreferredAppChosen, Modifier.fillMaxWidth())
            }
            LabeledCheckbox("Ask for a code before opening", changes.asksForCode) { isChecked ->
                actions.onChanged { it.copy(asksForCode = isChecked) }
            }
            MetalButton("Hide this app as something else", actions.onHide, Modifier.fillMaxWidth())
            if (item.customAction != null) {
                MetalButton("Delete this item", actions.onDelete, Modifier.fillMaxWidth())
            }
        }
        SaveOrCancel(draft.message, actions.onSave, actions.onCancel)
    }
}

@Composable
fun SaveOrCancel(message: String?, onSave: () -> Unit, onCancel: () -> Unit) {
    message?.let { Text(text = it, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MetalButton("Save", onSave, Modifier.weight(1f), isHighlighted = true)
        MetalButton("Cancel", onCancel, Modifier.weight(1f))
    }
}

@Composable
fun LabeledCheckbox(label: String, isChecked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().toggleable(isChecked, role = Role.Checkbox, onValueChange = onChecked),
    ) {
        Checkbox(checked = isChecked, onCheckedChange = null)
        Text(text = label)
    }
}

private fun findPictureChoices(item: Item, ownImages: List<ItemPicture.OwnImage>): List<PictureChoice> {
    val normalPicture = if (item.customAction == null) ItemPicture.AppIcon(item.id) else item.realPicture
    val ownChoices = ownImages.mapIndexed { index, picture -> PictureChoice(picture, "Your image ${index + 1}") }
    return (listOf(PictureChoice(normalPicture, "Normal icon")) + ownChoices).distinctBy { it.picture }
}
