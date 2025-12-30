package mg.giga.launcher.folders

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import mg.giga.launcher.items.Item
import mg.giga.launcher.ui.components.ItemImage
import mg.giga.launcher.ui.components.MetalButton
import mg.giga.launcher.ui.components.ScreenFrame

private val PAPER_COLOR = Color(0xFFDED0A6)
private val OLD_PAPER_COLOR = Color(0xFFB9A270)
private val BACK_PAPER_COLOR = Color(0xFF8A7446)
private val INK_COLOR = Color(0xFF2A1F12)
private val RED_PENCIL_COLOR = Color(0xFFA3160F)
private val PICTURE_ANGLES = listOf(-5f, 3f, -2f, 6f, -4f)

data class FolderActions(
    val onEquip: (Item) -> Unit = {},
    val onInspect: (Item) -> Unit = {},
    val onTakeOut: (Item) -> Unit = {},
    val onClose: () -> Unit = {},
)

@Composable
fun FolderScreen(
    folder: Item,
    contents: List<Item>,
    message: String?,
    actions: FolderActions,
    modifier: Modifier = Modifier,
) {
    var selectedItem by remember(folder.id) { mutableStateOf<Item?>(null) }
    val currentItem = selectedItem?.takeIf { selected -> contents.any { it.id == selected.id } }

    ScreenFrame(title = folder.name, modifier = modifier) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(start = 16.dp, top = 30.dp, end = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp).drawBehind { drawPaper() },
        ) {
            itemsIndexed(contents, key = { _, item -> item.id.value }) { index, item ->
                val isSelected = item.id == currentItem?.id
                ItemOnPaper(item, PICTURE_ANGLES[index % PICTURE_ANGLES.size], isSelected) {
                    selectedItem = item.takeUnless { isSelected }
                }
            }
        }
        Text(
            text = message ?: currentItem?.description ?: "Select an item.",
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        val hasSelection = currentItem != null
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetalButton("Equip", { currentItem?.let(actions.onEquip) }, Modifier.weight(1f), isHighlighted = hasSelection, isEnabled = hasSelection)
            MetalButton("Inspect", { currentItem?.let(actions.onInspect) }, Modifier.weight(1f), isEnabled = hasSelection)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetalButton("Take out", { currentItem?.let(actions.onTakeOut) }, Modifier.weight(1f), isEnabled = hasSelection)
            MetalButton("Back", actions.onClose, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ItemOnPaper(item: Item, angle: Float, isSelected: Boolean, onTapped: () -> Unit) {
    val redFrame = if (isSelected) Modifier.border(3.dp, RED_PENCIL_COLOR) else Modifier
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = redFrame
            .clickable(role = Role.Button, onClick = onTapped)
            .semantics { selected = isSelected }
            .padding(6.dp),
    ) {
        ItemImage(item.picture, Modifier.rotate(angle).size(70.dp))
        Text(
            text = item.name,
            style = MaterialTheme.typography.bodySmall,
            color = INK_COLOR,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
        if (item.asksForCode) {
            Text(
                text = "Code",
                style = MaterialTheme.typography.titleSmall,
                color = PAPER_COLOR,
                modifier = Modifier.background(RED_PENCIL_COLOR).padding(horizontal = 4.dp),
            )
        }
    }
}

private fun DrawScope.drawPaper() {
    rotate(degrees = 1.6f) { drawRect(BACK_PAPER_COLOR) }
    drawRect(Brush.radialGradient(listOf(PAPER_COLOR, OLD_PAPER_COLOR), radius = size.maxDimension * 0.75f))
    val lineSpacing = 24.dp.toPx()
    generateSequence(lineSpacing) { it + lineSpacing }.takeWhile { it < size.height }.forEach { height ->
        drawLine(INK_COLOR.copy(alpha = 0.13f), Offset(0f, height), Offset(size.width, height), 1.dp.toPx())
    }
    drawRect(INK_COLOR, style = Stroke(2.dp.toPx()))
    drawPaperClip()
}

private fun DrawScope.drawPaperClip() {
    val wire = Stroke(3.dp.toPx())
    val metal = Color(0xFF9DA1AE)
    val left = size.width * 0.12f
    drawRect(metal, Offset(left, -8.dp.toPx()), Size(14.dp.toPx(), 36.dp.toPx()), style = wire)
    drawRect(metal, Offset(left + 4.dp.toPx(), 0f), Size(6.dp.toPx(), 20.dp.toPx()), style = wire)
}
