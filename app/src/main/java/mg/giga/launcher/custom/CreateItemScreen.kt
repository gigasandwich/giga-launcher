package mg.giga.launcher.custom

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mg.giga.launcher.editing.MAXIMUM_NAME_LENGTH
import mg.giga.launcher.editing.PictureChoice
import mg.giga.launcher.editing.PictureStrip
import mg.giga.launcher.editing.SaveOrCancel
import mg.giga.launcher.items.ItemPicture
import mg.giga.launcher.ui.components.Choice
import mg.giga.launcher.ui.components.ChoiceButtons
import mg.giga.launcher.ui.components.LauncherTextField
import mg.giga.launcher.ui.components.ScreenFrame

@Composable
fun CreateItemScreen(
    ownImages: List<ItemPicture.OwnImage>,
    onImagesAdded: (List<Uri>) -> Unit,
    onSave: (NewItem) -> String?,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var actionType by rememberSaveable { mutableStateOf(ActionType.Link) }
    var actionDetails by rememberSaveable { mutableStateOf("") }
    var pictureFileName by rememberSaveable { mutableStateOf<String?>(null) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    val chosenFileName = pictureFileName ?: ownImages.firstOrNull()?.fileName

    ScreenFrame(title = "Create an item", modifier = modifier) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            LauncherTextField(name, { name = it }, "Name", maximumLength = MAXIMUM_NAME_LENGTH)
            LauncherTextField(description, { description = it }, "Description", isSingleLine = false)
            Text(text = "Picture")
            PictureStrip(
                choices = ownImages.mapIndexed { index, picture -> PictureChoice(picture, "Your image ${index + 1}") },
                selectedPicture = chosenFileName?.let(ItemPicture::OwnImage),
                onChosen = { choice -> pictureFileName = (choice.picture as? ItemPicture.OwnImage)?.fileName },
                onImagesAdded = onImagesAdded,
            )
            Text(text = "What Equip does")
            ChoiceButtons(ActionType.entries.map { Choice(it, it.label) }, actionType) { actionType = it }
            LauncherTextField(
                value = actionDetails,
                onValueChange = { actionDetails = it },
                label = actionType.question,
                maximumLength = 2000,
                isSingleLine = actionType != ActionType.Note,
            )
        }
        SaveOrCancel(
            message = message,
            onSave = { message = onSave(NewItem(name, description, chosenFileName, actionType, actionDetails)) },
            onCancel = onCancel,
        )
    }
}
