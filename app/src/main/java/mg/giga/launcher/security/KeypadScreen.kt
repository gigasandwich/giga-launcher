package mg.giga.launcher.security

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mg.giga.launcher.ui.components.MetalButton
import mg.giga.launcher.ui.components.ScreenFrame
import mg.giga.launcher.ui.theme.LocalPalette

@Composable
fun KeypadScreen(
    state: CodeEntryState,
    onDigitEntered: (Int) -> Unit,
    onCleared: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenFrame(title = state.step.title, modifier = modifier) {
        Spacer(Modifier.weight(1f))
        state.message?.let { Text(text = it, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
        EnteredDigits(state.digits.length)
        listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9)).forEach { rowDigits ->
            KeypadRow { rowDigits.forEach { digit -> KeypadKey("$digit", { onDigitEntered(digit) }, Modifier.weight(1f)) } }
        }
        KeypadRow {
            KeypadKey("Clear", onCleared, Modifier.weight(1f))
            KeypadKey("0", { onDigitEntered(0) }, Modifier.weight(1f))
            KeypadKey("Back", onClose, Modifier.weight(1f))
        }
    }
}

@Composable
private fun EnteredDigits(digitCount: Int) {
    Text(
        text = "*".repeat(digitCount).padEnd(CODE_LENGTH, '-'),
        style = MaterialTheme.typography.displayLarge.copy(letterSpacing = 18.sp),
        color = Color(0xFFFF4A3D),
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF140303))
            .border(2.dp, LocalPalette.current.darkCase)
            .padding(vertical = 8.dp)
            .semantics { contentDescription = "$digitCount of $CODE_LENGTH digits entered" },
    )
}

@Composable
private fun KeypadRow(content: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp), content = content)
}

@Composable
private fun KeypadKey(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    MetalButton(text = label, onClick = onClick, minimumHeight = 58.dp, modifier = modifier)
}
