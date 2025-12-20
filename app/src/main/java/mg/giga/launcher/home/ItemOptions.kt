package mg.giga.launcher.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mg.giga.launcher.ui.components.MetalButton
import mg.giga.launcher.ui.components.brassCase

data class ItemOption(val label: String, val onChosen: () -> Unit)

@Composable
fun ItemOptions(options: List<ItemOption>, areEnabled: Boolean, modifier: Modifier = Modifier) {
    Column(modifier.brassCase(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        options.forEach { option ->
            MetalButton(
                text = option.label,
                onClick = option.onChosen,
                isEnabled = areEnabled,
                minimumHeight = 42.dp,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
