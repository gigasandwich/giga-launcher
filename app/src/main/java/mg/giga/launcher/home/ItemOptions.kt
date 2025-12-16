package mg.giga.launcher.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mg.giga.launcher.ui.components.MetalButton

@Composable
fun ItemOptions(
    isMovingItem: Boolean,
    onEquip: () -> Unit,
    onMove: () -> Unit,
    onDrop: () -> Unit,
    onCancelMove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (isMovingItem) {
            MetalButton(text = "Cancel", onClick = onCancelMove, modifier = Modifier.fillMaxWidth())
        } else {
            MetalButton(text = "Equip", onClick = onEquip, isHighlighted = true, modifier = Modifier.fillMaxWidth())
            MetalButton(text = "Move", onClick = onMove, modifier = Modifier.fillMaxWidth())
            MetalButton(text = "Drop", onClick = onDrop, modifier = Modifier.fillMaxWidth())
        }
    }
}
