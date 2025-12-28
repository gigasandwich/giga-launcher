package mg.giga.launcher.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import mg.giga.launcher.R
import mg.giga.launcher.battery.BatteryCondition
import mg.giga.launcher.items.Item
import mg.giga.launcher.items.ItemPicture
import mg.giga.launcher.ui.components.ItemImage
import mg.giga.launcher.ui.components.brassCase
import mg.giga.launcher.ui.components.rememberItemPicture
import mg.giga.launcher.ui.components.sunkenScreen
import mg.giga.launcher.ui.theme.color
import mg.giga.launcher.ui.theme.mixWith

@Composable
fun StatusRow(
    ownerName: String,
    portraitFileName: String?,
    batteryPercentage: Int?,
    lastOpenedItem: Item?,
    onPortraitTapped: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val condition = batteryPercentage?.let { BatteryCondition.fromPercentage(it) }
    Row(modifier.fillMaxWidth().height(128.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        SideCase(
            title = ownerName.ifBlank { "You" },
            titleBackground = Color(0xFF060609),
            modifier = Modifier.clickable(onClickLabel = "Open setup", role = Role.Button, onClick = onPortraitTapped),
        ) {
            Portrait(condition, portraitFileName, Modifier.fillMaxSize().sunkenScreen())
        }
        ConditionCase(batteryPercentage, condition, Modifier.weight(1f))
        SideCase(title = "Last used") {
            Box(Modifier.fillMaxSize().sunkenScreen(), contentAlignment = Alignment.Center) {
                lastOpenedItem?.let { ItemImage(it.picture, Modifier.fillMaxSize().padding(4.dp)) }
            }
        }
    }
}

@Composable
private fun SideCase(
    title: String,
    titleBackground: Color = Color.Transparent,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.width(88.dp).fillMaxHeight().brassCase(),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.fillMaxWidth().background(titleBackground),
        )
        content()
    }
}

@Composable
private fun Portrait(condition: BatteryCondition?, ownFileName: String?, modifier: Modifier = Modifier) {
    val ownPortrait = ownFileName?.let { rememberItemPicture(ItemPicture.OwnImage(it)) }
    Image(
        bitmap = ownPortrait ?: ImageBitmap.imageResource(R.drawable.default_portrait),
        contentDescription = "Your portrait",
        contentScale = ContentScale.Crop,
        filterQuality = FilterQuality.None,
        colorFilter = condition?.let { portraitFilterFor(it) },
        modifier = modifier,
    )
}

@Composable
private fun ConditionCase(batteryPercentage: Int?, condition: BatteryCondition?, modifier: Modifier = Modifier) {
    val conditionName = condition?.name ?: "Unknown"
    val conditionColor = condition?.color ?: MaterialTheme.colorScheme.onBackground
    Column(
        modifier = modifier.fillMaxHeight().brassCase().semantics(mergeDescendants = true) {
            contentDescription = "Condition $conditionName, battery ${batteryPercentage ?: "unknown"} percent"
        },
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Condition",
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = conditionName,
                style = MaterialTheme.typography.titleSmall,
                color = conditionColor,
                maxLines = 1,
                modifier = Modifier
                    .background(conditionColor.mixWith(Color.Black, shareKept = 0.09f))
                    .padding(horizontal = 5.dp),
            )
        }
        Box(Modifier.fillMaxSize().sunkenScreen()) {
            condition?.let { HeartMonitor(it, Modifier.fillMaxSize()) }
            batteryPercentage?.let {
                Text(
                    text = "$it%",
                    style = MaterialTheme.typography.titleMedium,
                    color = conditionColor,
                    modifier = Modifier.align(Alignment.BottomStart).padding(start = 5.dp, bottom = 2.dp),
                )
            }
        }
    }
}
