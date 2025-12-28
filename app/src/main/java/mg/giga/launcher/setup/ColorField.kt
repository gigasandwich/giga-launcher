package mg.giga.launcher.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import mg.giga.launcher.ui.components.MetalButton
import mg.giga.launcher.ui.components.brassCase
import mg.giga.launcher.ui.theme.LocalPalette

@Composable
fun ColorField(label: String, color: Int, onChosen: (Int) -> Unit, modifier: Modifier = Modifier) {
    var isOpen by remember { mutableStateOf(false) }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label)
        Box(
            Modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(Color(color))
                .border(2.dp, LocalPalette.current.lightCase)
                .clickable(role = Role.Button) { isOpen = true }
                .semantics { contentDescription = "$label color" },
        )
    }
    if (isOpen) {
        Dialog(onDismissRequest = { isOpen = false }) {
            ColorSliders(label, color, onChosen = { isOpen = false; onChosen(it) })
        }
    }
}

@Composable
private fun ColorSliders(label: String, startingColor: Int, onChosen: (Int) -> Unit) {
    val startingParts = remember { FloatArray(3).also { android.graphics.Color.colorToHSV(startingColor, it) } }
    var hue by remember { mutableStateOf(startingParts[0]) }
    var saturation by remember { mutableStateOf(startingParts[1]) }
    var brightness by remember { mutableStateOf(startingParts[2]) }
    val chosenColor = android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, brightness))

    Column(
        modifier = Modifier.background(LocalPalette.current.background).brassCase(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(text = "$label color")
        Box(Modifier.fillMaxWidth().height(56.dp).background(Color(chosenColor)))
        LabeledSlider("Hue", hue, 0f..360f) { hue = it }
        LabeledSlider("Saturation", saturation, 0f..1f) { saturation = it }
        LabeledSlider("Brightness", brightness, 0f..1f) { brightness = it }
        MetalButton("Use this color", { onChosen(chosenColor) }, Modifier.fillMaxWidth(), isHighlighted = true)
    }
}

@Composable
private fun LabeledSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChanged: (Float) -> Unit) {
    Text(text = label)
    Slider(value, onChanged, Modifier.semantics { contentDescription = label }, valueRange = range)
}
