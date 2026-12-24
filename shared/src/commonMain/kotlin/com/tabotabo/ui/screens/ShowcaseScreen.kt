package com.tabotabo.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.tabotabo.ui.button.ActionStack
import com.tabotabo.ui.button.IconAction
import com.tabotabo.ui.button.PrimaryButton
import com.tabotabo.ui.button.SecondaryButton
import com.tabotabo.ui.layout.CardList
import com.tabotabo.ui.layout.ScreenHeader
import com.tabotabo.ui.layout.ScreenScaffold
import com.tabotabo.ui.motion.PopInContent
import com.tabotabo.ui.motion.celebrate
import com.tabotabo.ui.motion.pulse
import com.tabotabo.ui.surface.SelectablePillRow
import com.tabotabo.ui.surface.TabotaboBottomSheetAlert
import com.tabotabo.ui.surface.TabotaboBottomSheetMessage
import com.tabotabo.ui.surface.TabotaboBottomSheetMultipleOptionSelector
import com.tabotabo.ui.surface.TabotaboBottomSheetSingleOptionSelector
import com.tabotabo.ui.surface.TabotaboCard
import com.tabotabo.ui.surface.TabotaboComboBox
import com.tabotabo.ui.surface.TabotaboDialog
import com.tabotabo.ui.surface.TabotaboSwitch
import com.tabotabo.ui.surface.Tag
import com.tabotabo.ui.text.Subtitle
import com.tabotabo.ui.theme.TabotaboTheme
import com.tabotabo.ui.typography.heroTitle

/** The cards the showcase lists, one per family of components. */
private enum class ShowcaseItem { Highlight, Choices, ComboBoxes, Switches, Sheets, Counter, DistinctColors, Working }

/** The bottom sheets the sheets card can open. */
private enum class SheetDemo { Alert, Message, SingleChoice, MultipleChoice }

/** Every this-many taps, the counter card celebrates. */
private const val CELEBRATE_EVERY = 5

/**
 * A tour of the design system: an emphasis header, a list of component cards, and the screen's
 * actions. On the web, settings open from a header icon instead of a full-width button.
 */
@Composable
internal fun ShowcaseScreen(webLayout: Boolean, onOpenSettings: () -> Unit) {
    var showDialog by rememberSaveable { mutableStateOf(false) }

    ScreenScaffold(
        webLayout = webLayout,
        header = {
            ScreenHeader(
                subtitle = "One random hue, outlined cards, and type that carries the design.",
                subtitleMinLines = 2,
                actions = {
                    if (webLayout) {
                        IconAction(onClick = onOpenSettings, contentDescription = "Settings") { SettingsIcon() }
                    }
                },
            ) {
                UnfocusedText("Tabotabo")
                FocusedText("UI")
            }
        },
        actions = {
            PrimaryButton(text = "Open a dialog", onClick = { showDialog = true })
            if (!webLayout) SecondaryButton(text = "Settings", onClick = onOpenSettings)
        },
    ) {
        CardList(items = ShowcaseItem.entries, key = { it }) { item ->
            when (item) {
                ShowcaseItem.Highlight -> HighlightCard()
                ShowcaseItem.Choices -> ChoicesCard()
                ShowcaseItem.ComboBoxes -> ComboBoxesCard()
                ShowcaseItem.Switches -> SwitchesCard()
                ShowcaseItem.Sheets -> SheetsCard()
                ShowcaseItem.Counter -> CounterCard()
                ShowcaseItem.DistinctColors -> DistinctColorsCard()
                ShowcaseItem.Working -> WorkingCard()
            }
        }
    }

    if (showDialog) {
        TabotaboDialog(
            onDismissRequest = { showDialog = false },
            confirmText = "Got it",
            onConfirm = { showDialog = false },
            dismissText = "Close",
            title = { Formatted("Dialogs follow the %s rule", "emphasis") },
        ) {
            Subtitle(text = "An outlined surface, a left-aligned title, and primary text actions.", maxLines = Int.MAX_VALUE)
        }
    }
}

/** Title and muted description shared by every showcase card. */
@Composable
private fun CardHeading(title: String, description: String) {
    Text(text = title, color = TabotaboTheme.colors.accent, style = TabotaboTheme.typography.labelLarge)
    Spacer(Modifier.height(TabotaboTheme.dimensions.spacing.xs))
    Subtitle(text = description)
}

/** A card whose outline turns primary while highlighted; tapping toggles it. */
@Composable
private fun HighlightCard() {
    var highlighted by rememberSaveable { mutableStateOf(false) }
    TabotaboCard(modifier = Modifier.fillMaxWidth(), highlighted = highlighted, onClick = { highlighted = !highlighted }) {
        CardHeading(
            title = if (highlighted) "Highlighted" else "Outlined card",
            description = "Tap to switch the outline to primary.",
        )
    }
}

/** A 3-way choice as equal-width pills. */
@Composable
private fun ChoicesCard() {
    val options = listOf("Small", "Medium", "Large")
    var selected by rememberSaveable { mutableStateOf(options[1]) }
    TabotaboCard(modifier = Modifier.fillMaxWidth()) {
        CardHeading(title = "Selectable pills", description = "The selected one is outlined in primary.")
        Spacer(Modifier.height(TabotaboTheme.dimensions.spacing.m))
        SelectablePillRow(options = options, selected = selected, onSelect = { selected = it }, label = { it })
    }
}

/** A combo box for one value and one for several; tapping either opens its sheet. */
@Composable
private fun ComboBoxesCard() {
    val sizes = listOf("Small", "Medium", "Large")
    val toppings = listOf("Basil", "Olives", "Capers")
    var size by rememberSaveable { mutableStateOf(sizes[1]) }
    var chosen by remember { mutableStateOf(setOf(toppings.first())) }
    TabotaboCard(modifier = Modifier.fillMaxWidth()) {
        CardHeading(title = "Combo boxes", description = "The value on a muted primary surface; tap to change it.")
        Spacer(Modifier.height(TabotaboTheme.dimensions.spacing.m))
        TabotaboComboBox(options = sizes, selected = size, onSelect = { size = it }, label = { it }) { UnfocusedText("Pick a"); FocusedText("size") }
        Spacer(Modifier.height(TabotaboTheme.dimensions.spacing.s))
        TabotaboComboBox(options = toppings, selected = chosen, onSelectionChange = { chosen = it }, label = { it }) {
            UnfocusedText("Pick your")
            FocusedText("toppings")
        }
    }
}

/** A switch, and a second one that is only enabled while the first is on. */
@Composable
private fun SwitchesCard() {
    var sounds by rememberSaveable { mutableStateOf(true) }
    var haptics by rememberSaveable { mutableStateOf(false) }
    TabotaboCard(modifier = Modifier.fillMaxWidth()) {
        CardHeading(title = "Switches", description = "Tap the text or the power button to toggle.")
        Spacer(Modifier.height(TabotaboTheme.dimensions.spacing.m))
        TabotaboSwitch(checked = sounds, onCheckedChange = { sounds = it }, trueText = "Sounds on", falseText = "Sounds off")
        Spacer(Modifier.height(TabotaboTheme.dimensions.spacing.s))
        TabotaboSwitch(
            checked = haptics,
            onCheckedChange = { haptics = it },
            enabled = sounds,
            trueText = "Haptics on",
            falseText = "Haptics off",
        )
    }
}

/** One button per kind of bottom sheet; the two selectors remember what was picked. */
@Composable
private fun SheetsCard() {
    var open by rememberSaveable { mutableStateOf<SheetDemo?>(null) }
    TabotaboCard(modifier = Modifier.fillMaxWidth()) {
        CardHeading(title = "Bottom sheets", description = "They slide up to ask, tell, or offer a choice.")
        Spacer(Modifier.height(TabotaboTheme.dimensions.spacing.m))
        ActionStack {
            SecondaryButton(text = "Alert", onClick = { open = SheetDemo.Alert })
            SecondaryButton(text = "Message", onClick = { open = SheetDemo.Message })
            SecondaryButton(text = "Single choice", onClick = { open = SheetDemo.SingleChoice })
            SecondaryButton(text = "Multiple choice", onClick = { open = SheetDemo.MultipleChoice })
        }
    }

    val cities = listOf("Lisbon", "Porto", "Faro")
    var city by rememberSaveable { mutableStateOf(cities.first()) }
    var visited by remember { mutableStateOf(setOf(cities.first())) }
    val close = { open = null }
    when (open) {
        SheetDemo.Alert -> TabotaboBottomSheetAlert(
            onDismissRequest = close,
            description = "Its places and notes go with it.",
            title = { UnfocusedText("Delete this"); FocusedText("trip?") },
        ) { dismiss ->
            PrimaryButton(text = "Delete", onClick = dismiss)
            SecondaryButton(text = "Keep it", onClick = dismiss)
        }

        SheetDemo.Message -> TabotaboBottomSheetMessage(
            onDismissRequest = close,
            description = "Your preferences apply to every trip from now on.",
            icon = { SettingsIcon() },
        ) { UnfocusedText("Settings"); FocusedText("saved") }

        SheetDemo.SingleChoice -> TabotaboBottomSheetSingleOptionSelector(
            onDismissRequest = close,
            options = cities,
            selected = city,
            onSelect = { city = it },
            label = { it },
        ) { UnfocusedText("Where to"); FocusedText("next?") }

        SheetDemo.MultipleChoice -> TabotaboBottomSheetMultipleOptionSelector(
            onDismissRequest = close,
            options = cities,
            selected = visited,
            onSelectionChange = { visited = it },
            label = { it },
            optionIcon = { Box(Modifier.size(12.dp).background(LocalContentColor.current, CircleShape)) },
        ) { UnfocusedText("Where have you"); FocusedText("been?") }

        null -> Unit
    }
}

/** A big number that pops in on every tap and celebrates every [CELEBRATE_EVERY] taps. */
@Composable
private fun CounterCard() {
    var count by rememberSaveable { mutableIntStateOf(0) }
    TabotaboCard(modifier = Modifier.fillMaxWidth(), onClick = { count++ }) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Pop-in values", color = TabotaboTheme.colors.accent, style = TabotaboTheme.typography.labelLarge)
            Tag(text = "New")
        }
        Spacer(Modifier.height(TabotaboTheme.dimensions.spacing.xs))
        Subtitle(text = "Tap to count; every fifth tap celebrates.")
        PopInContent(
            targetState = count,
            modifier = Modifier.fillMaxWidth().celebrate(count / CELEBRATE_EVERY),
        ) { value ->
            Text(text = value.toString(), color = TabotaboTheme.colors.primary, style = TabotaboTheme.typography.heroTitle)
        }
    }
}

/** Distinct golden-angle colors for things that must be told apart. */
@Composable
private fun DistinctColorsCard() {
    val colors = TabotaboTheme.colors
    TabotaboCard(modifier = Modifier.fillMaxWidth()) {
        CardHeading(title = "Distinct colors", description = "People and series step around the wheel.")
        Spacer(Modifier.height(TabotaboTheme.dimensions.spacing.m))
        Row(horizontalArrangement = Arrangement.spacedBy(TabotaboTheme.dimensions.spacing.s)) {
            listOf("Ana", "Ben", "Cleo", "Dev").forEachIndexed { index, name ->
                Tag(text = name, color = colors.distinct(index))
            }
        }
    }
}

/** A pulsing "working" label. */
@Composable
private fun WorkingCard() {
    TabotaboCard(modifier = Modifier.fillMaxWidth()) {
        CardHeading(title = "Working labels", description = "A gentle pulse while something is in progress.")
        Spacer(Modifier.height(TabotaboTheme.dimensions.spacing.m))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).background(TabotaboTheme.colors.primary, CircleShape))
            Spacer(Modifier.size(TabotaboTheme.dimensions.spacing.s))
            Text(
                text = "Thinking…",
                color = TabotaboTheme.colors.primary,
                style = TabotaboTheme.typography.labelMedium,
                modifier = Modifier.pulse(active = true),
            )
        }
    }
}

/** A settings gear drawn as simple strokes in `LocalContentColor`. */
@Composable
private fun SettingsIcon() {
    val color = LocalContentColor.current
    Canvas(modifier = Modifier.size(24.dp)) {
        val stroke = size.minDimension * 0.11f
        val center = Offset(size.width / 2, size.height / 2)
        val ring = size.minDimension * 0.24f
        drawCircle(color, ring, center, style = Stroke(stroke))
        repeat(8) { index ->
            val angle = index * kotlin.math.PI / 4
            val direction = Offset(kotlin.math.cos(angle).toFloat(), kotlin.math.sin(angle).toFloat())
            drawLine(
                color,
                center + direction * (ring + stroke),
                center + direction * (size.minDimension / 2 - stroke / 2),
                stroke,
                StrokeCap.Round,
            )
        }
    }
}
