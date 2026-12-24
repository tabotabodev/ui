package com.tabotabo.website.pages

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.tabotabo.ui.button.PrimaryButton
import com.tabotabo.ui.button.SecondaryButton
import com.tabotabo.ui.layout.ScreenHeader
import com.tabotabo.ui.layout.ScreenScaffold
import com.tabotabo.ui.motion.PopInContent
import com.tabotabo.ui.motion.celebrate
import com.tabotabo.ui.motion.pulse
import com.tabotabo.ui.surface.TabotaboBottomSheetAlert
import com.tabotabo.ui.surface.TabotaboBottomSheetMessage
import com.tabotabo.ui.surface.TabotaboBottomSheetMultipleOptionSelector
import com.tabotabo.ui.surface.TabotaboBottomSheetSingleOptionSelector
import com.tabotabo.ui.surface.TabotaboCard
import com.tabotabo.ui.surface.TabotaboComboBox
import com.tabotabo.ui.surface.TabotaboSwitch
import com.tabotabo.ui.text.EmphasisTextScope
import com.tabotabo.ui.text.TypewriterText
import com.tabotabo.ui.text.rememberTypewriterState
import com.tabotabo.ui.theme.TabotaboTheme

/*
 * Live demos shared by several pages. Each is the real library component, not a picture of one.
 */

/** A phone-sized frame running a real portrait `ScreenScaffold`: header, cards and a pinned action. */
@Composable
internal fun PhoneFrame() {
    val shape = RoundedCornerShape(24.dp)
    val destinations = listOf("Lisbon" to "4 days · coast", "Kyoto" to "6 days · temples")
    var selected by remember { mutableStateOf(destinations.first().first) }
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .width(minOf(maxWidth, 360.dp))
                .height(512.dp)
                .clip(shape)
                .border(TabotaboTheme.dimensions.outlineWidth, TabotaboTheme.colors.outline, shape),
        ) {
            ScreenScaffold(
                header = {
                    ScreenHeader(subtitle = "Pick a destination.") {
                        UnfocusedText("Plan the")
                        FocusedText("trip")
                    }
                },
                actions = { PrimaryButton("Continue", onClick = {}) },
            ) {
                Column(
                    Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(TabotaboTheme.dimensions.spacing.s),
                ) {
                    destinations.forEach { (place, note) ->
                        TabotaboCard(
                            modifier = Modifier.fillMaxWidth(),
                            highlighted = place == selected,
                            onClick = { selected = place },
                        ) {
                            Text(place, color = TabotaboTheme.colors.accent, style = TabotaboTheme.typography.labelLarge)
                            Text(note, color = TabotaboTheme.colors.muted, style = TabotaboTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

/** A headline that types itself in, with a Replay button. */
@Composable
internal fun TypewriterDemo(content: EmphasisTextScope.() -> Unit) {
    var replay by remember { mutableIntStateOf(0) }
    TypewriterText(
        state = rememberTypewriterState(key = replay),
        style = TabotaboTheme.typography.headlineMedium,
        content = content,
    )
    SecondaryButton("Replay", onClick = { replay++ }, modifier = Modifier.widthIn(max = 180.dp))
}

/** A card counting taps: the number pops in, and every fifth tap celebrates. */
@Composable
internal fun CounterDemo() {
    var count by remember { mutableIntStateOf(0) }
    TabotaboCard(modifier = Modifier.fillMaxWidth(), onClick = { count++ }) {
        Text("Tap to count", color = TabotaboTheme.colors.muted, style = TabotaboTheme.typography.labelMedium)
        PopInContent(targetState = count, modifier = Modifier.celebrate(count / 5), contentAlignment = Alignment.CenterStart) {
            Text("$it", color = TabotaboTheme.colors.primary, style = TabotaboTheme.typography.displayLarge)
        }
    }
}

/** A "Thinking…" label with a dot, pulsing while work is in progress. */
@Composable
internal fun ThinkingLabel() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(TabotaboTheme.colors.primary))
        Spacer(Modifier.width(TabotaboTheme.dimensions.spacing.s))
        Text(
            "Thinking…",
            Modifier.pulse(active = true),
            color = TabotaboTheme.colors.primary,
            style = TabotaboTheme.typography.labelMedium,
        )
    }
}

/** An "i" in a circle, drawn as strokes in `LocalContentColor`. */
@Composable
internal fun InfoIcon() {
    val color = LocalContentColor.current
    Canvas(Modifier.size(24.dp)) {
        val stroke = size.minDimension * 0.09f
        drawCircle(color, size.minDimension * 0.42f, style = Stroke(stroke))
        val x = size.width / 2
        drawLine(color, Offset(x, size.height * 0.45f), Offset(x, size.height * 0.72f), stroke, StrokeCap.Round)
        drawCircle(color, stroke * 0.7f, Offset(x, size.height * 0.31f))
    }
}

/** A combo box that closes on pick, and one for several values that stays open until closed. */
@Composable
internal fun ComboBoxDemo() {
    val sizes = listOf("Small", "Medium", "Large")
    val toppings = listOf("Basil", "Olives", "Capers")
    var size by remember { mutableStateOf(sizes[1]) }
    var chosen by remember { mutableStateOf(setOf(toppings.first())) }
    TabotaboComboBox(sizes, size, onSelect = { size = it }, label = { it }, dismissOnOptionSelection = true) {
        UnfocusedText("Pick a")
        FocusedText("size")
    }
    TabotaboComboBox(toppings, chosen, onSelectionChange = { chosen = it }, label = { it }) {
        UnfocusedText("Pick your")
        FocusedText("toppings")
    }
}

/** A working switch, and a disabled one. */
@Composable
internal fun SwitchDemo() {
    var sounds by remember { mutableStateOf(true) }
    TabotaboSwitch(sounds, onCheckedChange = { sounds = it }, trueText = "Sounds on", falseText = "Sounds off")
    TabotaboSwitch(checked = false, onCheckedChange = {}, enabled = false, falseText = "Unavailable")
}

/** The bottom sheets [SheetsDemo] can open. */
private enum class SheetDemo { Alert, Message, SingleChoice, MultipleChoice }

/** Buttons that open an alert and a message sheet. */
@Composable
internal fun SheetsDemo() {
    var open by remember { mutableStateOf<SheetDemo?>(null) }
    SecondaryButton("Open the alert", onClick = { open = SheetDemo.Alert }, modifier = Modifier.widthIn(max = 256.dp))
    SecondaryButton("Open the message", onClick = { open = SheetDemo.Message }, modifier = Modifier.widthIn(max = 256.dp))
    if (open == SheetDemo.Alert) {
        TabotaboBottomSheetAlert(
            onDismissRequest = { open = null },
            description = "Its places and notes go with it.",
            icon = { InfoIcon() },
            title = { UnfocusedText("Delete this"); FocusedText("trip?") },
        ) { dismiss ->
            PrimaryButton("Delete", onClick = dismiss)
            SecondaryButton("Keep it", onClick = dismiss)
        }
    }
    if (open == SheetDemo.Message) {
        TabotaboBottomSheetMessage(
            onDismissRequest = { open = null },
            description = "Your packing list is up to date on every device.",
        ) { UnfocusedText("Changes"); FocusedText("saved") }
    }
}

/** Buttons that open a single and a multiple option selector; both remember what was picked. */
@Composable
internal fun SelectorSheetsDemo() {
    val cities = listOf("Lisbon", "Porto", "Faro")
    var open by remember { mutableStateOf<SheetDemo?>(null) }
    var city by remember { mutableStateOf(cities.first()) }
    var visited by remember { mutableStateOf(setOf(cities.first())) }
    SecondaryButton("Pick one", onClick = { open = SheetDemo.SingleChoice }, modifier = Modifier.widthIn(max = 256.dp))
    SecondaryButton("Pick several", onClick = { open = SheetDemo.MultipleChoice }, modifier = Modifier.widthIn(max = 256.dp))
    if (open == SheetDemo.SingleChoice) {
        TabotaboBottomSheetSingleOptionSelector(
            onDismissRequest = { open = null },
            options = cities,
            selected = city,
            onSelect = { city = it },
            label = { it },
        ) { UnfocusedText("Where to"); FocusedText("next?") }
    }
    if (open == SheetDemo.MultipleChoice) {
        TabotaboBottomSheetMultipleOptionSelector(
            onDismissRequest = { open = null },
            options = cities,
            selected = visited,
            onSelectionChange = { visited = it },
            label = { it },
        ) { UnfocusedText("Where have you"); FocusedText("been?") }
    }
}

/** A card that switches between resting and highlighted when tapped. */
@Composable
internal fun HighlightDemo(title: String = "Weekend in Lisbon", note: String = "4 days · 2 travellers") {
    var highlighted by remember { mutableStateOf(true) }
    TabotaboCard(
        modifier = Modifier.fillMaxWidth(),
        highlighted = highlighted,
        onClick = { highlighted = !highlighted },
    ) {
        Text(title, color = TabotaboTheme.colors.accent, style = TabotaboTheme.typography.labelLarge)
        Text(note, color = TabotaboTheme.colors.muted, style = TabotaboTheme.typography.bodySmall)
    }
}
