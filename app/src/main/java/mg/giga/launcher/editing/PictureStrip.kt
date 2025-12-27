package mg.giga.launcher.editing

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import mg.giga.launcher.items.ItemPicture
import mg.giga.launcher.ui.components.ItemImage
import mg.giga.launcher.ui.components.MetalButton
import mg.giga.launcher.ui.components.sunkenScreen
import mg.giga.launcher.ui.theme.LocalPalette

private const val PICTURES_PER_ARROW = 3

data class PictureChoice(val picture: ItemPicture, val name: String)

@Composable
fun PictureStrip(
    choices: List<PictureChoice>,
    selectedPicture: ItemPicture?,
    onChosen: (PictureChoice) -> Unit,
    onImagesAdded: ((List<Uri>) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val imagePicker = rememberLauncherForActivityResult(PickMultipleVisualMedia()) { imageAddresses ->
        if (imageAddresses.isNotEmpty()) onImagesAdded?.invoke(imageAddresses)
    }
    fun scrollBy(pictureCount: Int) {
        coroutineScope.launch {
            listState.animateScrollToItem((listState.firstVisibleItemIndex + pictureCount).coerceAtLeast(0))
        }
    }

    if (choices.isNotEmpty()) {
        Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            MetalButton("<", { scrollBy(-PICTURES_PER_ARROW) }, Modifier.semantics { contentDescription = "Pictures before" })
            LazyRow(Modifier.weight(1f).sunkenScreen().padding(4.dp), state = listState) {
                items(choices) { choice ->
                    PictureButton(choice, isSelected = choice.picture == selectedPicture) { onChosen(choice) }
                }
            }
            MetalButton(">", { scrollBy(PICTURES_PER_ARROW) }, Modifier.semantics { contentDescription = "Pictures after" })
        }
    }
    if (onImagesAdded != null) {
        MetalButton("+ Your images", { imagePicker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) })
    }
}

@Composable
private fun PictureButton(choice: PictureChoice, isSelected: Boolean, onClick: () -> Unit) {
    val selection = if (isSelected) Modifier.border(2.dp, LocalPalette.current.lightAccent) else Modifier
    Box(
        Modifier
            .then(selection)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = choice.name
                selected = isSelected
            }
            .padding(4.dp),
    ) {
        ItemImage(choice.picture, Modifier.size(52.dp))
    }
}
