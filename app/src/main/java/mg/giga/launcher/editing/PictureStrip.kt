package mg.giga.launcher.editing

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import mg.giga.launcher.items.ItemPicture
import mg.giga.launcher.ui.components.ArrowButton
import mg.giga.launcher.ui.components.ArrowDirection
import mg.giga.launcher.ui.components.ItemImage
import mg.giga.launcher.ui.components.sunkenScreen
import mg.giga.launcher.ui.theme.LocalPalette

private const val PICTURES_PER_ARROW = 6
private const val PICTURES_WITHOUT_SCROLLING = 3
private val PICTURE_SIZE = 64.dp

data class PictureChoice(val picture: ItemPicture, val name: String)

@Composable
fun PictureStrip(
    choices: List<PictureChoice>,
    selectedPicture: ItemPicture?,
    onChosen: (PictureChoice) -> Unit,
    onImagesAdded: (List<Uri>) -> Unit,
) {
    val imagePicker = rememberLauncherForActivityResult(PickMultipleVisualMedia()) { imageAddresses ->
        if (imageAddresses.isNotEmpty()) onImagesAdded(imageAddresses)
    }
    val addImages = { imagePicker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }

    if (choices.size > PICTURES_WITHOUT_SCROLLING) {
        ScrollingPictures(choices, selectedPicture, onChosen, addImages)
    } else {
        Row(Modifier.height(PICTURE_SIZE), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            choices.forEach { choice ->
                PictureButton(choice, isSelected = choice.picture == selectedPicture) { onChosen(choice) }
            }
            AddImagesButton(addImages, Modifier.weight(1f).fillMaxHeight())
        }
    }
}

@Composable
private fun ScrollingPictures(
    choices: List<PictureChoice>,
    selectedPicture: ItemPicture?,
    onChosen: (PictureChoice) -> Unit,
    onAddImages: () -> Unit,
) {
    val gridState = rememberLazyGridState()
    val coroutineScope = rememberCoroutineScope()
    fun scrollBy(pictureCount: Int) {
        coroutineScope.launch {
            gridState.animateScrollToItem((gridState.firstVisibleItemIndex + pictureCount).coerceAtLeast(0))
        }
    }

    Row(Modifier.height(PICTURE_SIZE * 2 + 16.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        ArrowButton(
            direction = ArrowDirection.Left,
            description = "Pictures before",
            onClick = { scrollBy(-PICTURES_PER_ARROW) },
            isEnabled = gridState.canScrollBackward,
            modifier = Modifier.fillMaxHeight(),
        )
        LazyHorizontalGrid(
            rows = GridCells.Fixed(2),
            state = gridState,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f).fillMaxHeight().sunkenScreen().padding(4.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) { AddImagesButton(onAddImages, Modifier.width(92.dp)) }
            items(choices) { choice ->
                PictureButton(choice, isSelected = choice.picture == selectedPicture) { onChosen(choice) }
            }
        }
        ArrowButton(
            direction = ArrowDirection.Right,
            description = "Pictures after",
            onClick = { scrollBy(PICTURES_PER_ARROW) },
            isEnabled = gridState.canScrollForward,
            modifier = Modifier.fillMaxHeight(),
        )
    }
}

@Composable
private fun PictureButton(choice: PictureChoice, isSelected: Boolean, onClick: () -> Unit) {
    val palette = LocalPalette.current
    Box(
        Modifier
            .size(PICTURE_SIZE)
            .background(palette.darkPanel)
            .border(2.dp, if (isSelected) palette.lightAccent else palette.panel)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = choice.name
                selected = isSelected
            }
            .padding(4.dp),
    ) {
        ItemImage(choice.picture, Modifier.fillMaxSize())
    }
}
