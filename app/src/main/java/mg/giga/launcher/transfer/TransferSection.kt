package mg.giga.launcher.transfer

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import mg.giga.launcher.editing.LabeledCheckbox
import mg.giga.launcher.setup.SetupSection
import mg.giga.launcher.ui.components.MetalButton

data class TransferActions(
    val state: TransferState = TransferState(),
    val onExport: (fileAddress: Uri, includesHiddenApps: Boolean) -> Unit = { _, _ -> },
    val onFileOpened: (Uri) -> Unit = {},
    val onImport: () -> Unit = {},
    val onForgetImport: () -> Unit = {},
    val onReset: () -> Unit = {},
)

@Composable
fun TransferSection(actions: TransferActions) {
    SetupSection("Backup") {
        var includesHiddenApps by rememberSaveable { mutableStateOf(false) }
        val filePlacePicker = rememberLauncherForActivityResult(CreateDocument("application/json")) { fileAddress ->
            fileAddress?.let { actions.onExport(it, includesHiddenApps) }
        }
        val filePicker = rememberLauncherForActivityResult(OpenDocument()) { it?.let(actions.onFileOpened) }

        LabeledCheckbox("Put hidden apps in the file too", includesHiddenApps) { includesHiddenApps = it }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetalButton("Export", { filePlacePicker.launch("giga-launcher.json") }, Modifier.weight(1f))
            MetalButton("Import", { filePicker.launch(arrayOf("application/json", "application/octet-stream", "text/plain")) }, Modifier.weight(1f))
        }
        actions.state.waitingSetup?.let { ImportQuestion(it, actions) }
        actions.state.message?.let {
            Text(text = it, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        }
    }
    SetupSection("Reset") { ResetQuestion(actions.onReset) }
}

@Composable
private fun ImportQuestion(sharedSetup: SharedSetup, actions: TransferActions) {
    val itemCount = sharedSetup.slots.count { it != null }
    Text(text = "This replaces your look, names and folders. It carries $itemCount items.")
    if (sharedSetup.linkAddresses.isNotEmpty()) {
        Text(text = "It has items that open these links:")
        sharedSetup.linkAddresses.forEach { Text(text = it) }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MetalButton("Use it", actions.onImport, Modifier.weight(1f), isHighlighted = true)
        MetalButton("Cancel", actions.onForgetImport, Modifier.weight(1f))
    }
}

@Composable
private fun ResetQuestion(onReset: () -> Unit) {
    var isAsking by rememberSaveable { mutableStateOf(false) }
    if (!isAsking) {
        MetalButton("Reset everything", { isAsking = true }, Modifier.fillMaxWidth())
        return
    }
    Text(text = "Names, pictures, folders and your code are erased. Hidden apps become visible.")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MetalButton("Erase", { isAsking = false; onReset() }, Modifier.weight(1f), isHighlighted = true)
        MetalButton("Keep", { isAsking = false }, Modifier.weight(1f))
    }
}
