package mg.giga.launcher.setup

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.AppRole
import mg.giga.launcher.apps.DefaultApps
import mg.giga.launcher.editing.LabeledCheckbox
import mg.giga.launcher.editing.PictureChoice
import mg.giga.launcher.editing.PictureStrip
import mg.giga.launcher.home.Portrait
import mg.giga.launcher.home.rememberHomeRoleRequest
import mg.giga.launcher.items.Item
import mg.giga.launcher.items.ItemPicture
import mg.giga.launcher.settings.ColorTheme
import mg.giga.launcher.settings.HomeBlock
import mg.giga.launcher.settings.HomeLayout
import mg.giga.launcher.settings.LauncherSettings
import mg.giga.launcher.settings.movedBy
import mg.giga.launcher.transfer.TransferActions
import mg.giga.launcher.transfer.TransferSection
import mg.giga.launcher.ui.components.Choice
import mg.giga.launcher.ui.components.ChoiceButtons
import mg.giga.launcher.ui.components.ChoiceField
import mg.giga.launcher.ui.components.LauncherTextField
import mg.giga.launcher.ui.components.MetalButton
import mg.giga.launcher.ui.components.ScreenFrame
import mg.giga.launcher.ui.components.sunkenScreen
import mg.giga.launcher.ui.theme.LocalPalette

private const val MAXIMUM_OWNER_NAME_LENGTH = 9

data class SetupActions(
    val onChanged: ((LauncherSettings) -> LauncherSettings) -> Unit = {},
    val onImagesAdded: (List<Uri>) -> Unit = {},
    val onSwitchLauncher: () -> Unit = {},
    val onChooseHomeApp: () -> Unit = {},
    val onAllowMessages: () -> Unit = {},
    val onChangeCode: () -> Unit = {},
    val onClose: () -> Unit = {},
)

@Composable
fun SetupScreen(
    settings: LauncherSettings,
    otherLaunchers: List<Choice<AppId>>,
    items: List<Item>,
    defaultApps: DefaultApps,
    actions: SetupActions,
    transferActions: TransferActions,
    modifier: Modifier = Modifier,
) {
    ScreenFrame(title = "Setup", modifier = modifier) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            OwnerSection(settings, actions)
            NormalLauncherSection(settings, otherLaunchers, actions)
            DefaultAppsSection(items, defaultApps, actions)
            MessagesSection(actions.onAllowMessages)
            LookSection(settings, actions)
            SetupSection("Code") {
                val label = if (settings.protectedCode == null) "Choose a code" else "Change the code"
                MetalButton(label, actions.onChangeCode, Modifier.fillMaxWidth())
            }
            TransferSection(transferActions)
        }
        MetalButton("Done", actions.onClose, Modifier.fillMaxWidth(), isHighlighted = true)
    }
}

@Composable
fun SetupSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        HorizontalDivider(thickness = 2.dp, color = LocalPalette.current.darkCase)
        Text(text = title, style = MaterialTheme.typography.titleLarge)
        content()
    }
}

@Composable
private fun OwnerSection(settings: LauncherSettings, actions: SetupActions) {
    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Portrait(condition = null, settings.portraitFileName, Modifier.size(104.dp).sunkenScreen())
        Column(Modifier.weight(1f)) {
            Text(text = "Name on the portrait")
            LauncherTextField(
                value = settings.ownerName,
                onValueChange = { name -> actions.onChanged { it.copy(ownerName = name) } },
                label = "Your name",
                maximumLength = MAXIMUM_OWNER_NAME_LENGTH,
            )
        }
    }
    PictureStrip(
        choices = settings.ownImageFileNames.mapIndexed { index, fileName ->
            PictureChoice(ItemPicture.OwnImage(fileName), "Your image ${index + 1}")
        },
        selectedPicture = settings.portraitFileName?.let(ItemPicture::OwnImage),
        onChosen = { choice ->
            actions.onChanged { it.copy(portraitFileName = (choice.picture as? ItemPicture.OwnImage)?.fileName) }
        },
        onImagesAdded = actions.onImagesAdded,
    )
    if (settings.portraitFileName != null) {
        MetalButton("Use the first portrait", { actions.onChanged { it.copy(portraitFileName = null) } }, Modifier.fillMaxWidth())
    }
}

@Composable
private fun NormalLauncherSection(
    settings: LauncherSettings,
    otherLaunchers: List<Choice<AppId>>,
    actions: SetupActions,
) = SetupSection("Normal launcher") {
    if (otherLaunchers.isNotEmpty()) {
        Text(text = "Exit goes to")
        ChoiceField(
            label = "Exit goes to",
            choices = otherLaunchers,
            selectedValue = settings.otherLauncherId ?: otherLaunchers.first().value,
            onChosen = { launcherId -> actions.onChanged { it.copy(otherLauncherId = launcherId) } },
            modifier = Modifier.fillMaxWidth(),
        )
        MetalButton("Switch to it now", actions.onSwitchLauncher, Modifier.fillMaxWidth())
    }
    rememberHomeRoleRequest()?.let { askToBeHomeApp ->
        MetalButton("Make this my home app", askToBeHomeApp, Modifier.fillMaxWidth(), isHighlighted = true)
    }
    MetalButton("Choose the phone's home app", actions.onChooseHomeApp, Modifier.fillMaxWidth())
}

@Composable
private fun DefaultAppsSection(
    items: List<Item>,
    defaultApps: DefaultApps,
    actions: SetupActions,
) = SetupSection("Default apps") {
    val appChoices = items.filter { !it.isHidden && it.customAction == null }
        .sortedBy { it.name.lowercase() }
        .map { Choice(it.id, it.name) }
    AppRole.entries.forEach { role ->
        val phoneDefault = defaultApps.phoneDefaults[role] ?: return@forEach
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = role.label, modifier = Modifier.weight(1f))
            ChoiceField(
                label = role.label,
                choices = appChoices,
                selectedValue = defaultApps.findAppToOpen(phoneDefault),
                onChosen = { appId -> actions.onChanged { it.copy(preferredApps = it.preferredApps + (role to appId)) } },
                modifier = Modifier.weight(2f),
            )
        }
    }
}

@Composable
private fun MessagesSection(onAllowMessages: () -> Unit) = SetupSection("Messages") {
    MetalButton("Notification access", onAllowMessages, Modifier.fillMaxWidth())
}

@Composable
private fun LookSection(settings: LauncherSettings, actions: SetupActions) = SetupSection("Look") {
    ChoiceButtons(HomeLayout.entries.map { Choice(it, it.label) }, settings.layout) { layout ->
        actions.onChanged { it.copy(layout = layout) }
    }
    if (settings.layout == HomeLayout.Stacked) BlockOrder(settings.stackedBlocks, actions)
    ColorTheme.entries.chunked(2).forEach { themes ->
        ChoiceButtons(themes.map { Choice(it.colors, it.label) }, settings.colors) { colors ->
            actions.onChanged { it.copy(colors = colors) }
        }
    }
    val colors = settings.colors
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ColorField("Panels", colors.panel, { color -> actions.onChanged { it.copy(colors = colors.copy(panel = color)) } }, Modifier.weight(1f))
        ColorField("Frames", colors.case, { color -> actions.onChanged { it.copy(colors = colors.copy(case = color)) } }, Modifier.weight(1f))
        ColorField("Accent", colors.accent, { color -> actions.onChanged { it.copy(colors = colors.copy(accent = color)) } }, Modifier.weight(1f))
        ColorField("Text", colors.text, { color -> actions.onChanged { it.copy(colors = colors.copy(text = color)) } }, Modifier.weight(1f))
    }
    LabeledCheckbox("Old TV scanlines", settings.hasScanlines) { isChecked -> actions.onChanged { it.copy(hasScanlines = isChecked) } }
}

@Composable
private fun BlockOrder(blocks: List<HomeBlock>, actions: SetupActions) {
    fun move(block: HomeBlock, change: Int) =
        actions.onChanged { it.copy(stackedBlocks = it.stackedBlocks.movedBy(block, change)) }

    Text(text = "Screen order")
    blocks.forEach { block ->
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(text = block.label, modifier = Modifier.weight(1f))
            MetalButton("Up", { move(block, -1) }, Modifier.semantics { contentDescription = "Move ${block.label} up" }, isEnabled = block != blocks.first())
            MetalButton("Down", { move(block, 1) }, Modifier.semantics { contentDescription = "Move ${block.label} down" }, isEnabled = block != blocks.last())
        }
    }
}
