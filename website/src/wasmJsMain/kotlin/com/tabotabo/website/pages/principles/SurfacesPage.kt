package com.tabotabo.website.pages.principles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tabotabo.ui.button.ActionStack
import com.tabotabo.ui.button.IconAction
import com.tabotabo.ui.button.PrimaryButton
import com.tabotabo.ui.button.SecondaryButton
import com.tabotabo.ui.color.HueState
import com.tabotabo.ui.surface.SelectablePill
import com.tabotabo.ui.surface.SelectablePillRow
import com.tabotabo.ui.surface.TabotaboCard
import com.tabotabo.ui.surface.TabotaboDialog
import com.tabotabo.ui.surface.TabotaboOptionItem
import com.tabotabo.ui.surface.Tag
import com.tabotabo.ui.text.Subtitle
import com.tabotabo.ui.theme.TabotaboTheme
import com.tabotabo.website.CodeHint
import com.tabotabo.website.Paragraph
import com.tabotabo.website.SitePage
import com.tabotabo.website.SitePageScaffold
import com.tabotabo.website.SpecTable
import com.tabotabo.website.SubSection
import com.tabotabo.website.ThemePreview
import com.tabotabo.website.pages.ComboBoxDemo
import com.tabotabo.website.pages.InfoIcon
import com.tabotabo.website.pages.SheetsDemo
import com.tabotabo.website.pages.SwitchDemo

/**
 * Surfaces: the rules behind cards, buttons, pills, tags and dialogs (which color, width and
 * state), each beside a live preview with the shared Light / Dark toggle. How to use each one in
 * code is on the Components page.
 */
@Composable
internal fun SurfacesPage(hueState: HueState) {
    SitePageScaffold(page = SitePage.Surfaces) {
        Paragraph {
            +"Cards and buttons are thin outlines one step off the background. Nothing casts a shadow. Only the one "
            +"thing that needs attention stands out: its outline turns primary. The code for each component is on the "
            link("Components", SitePage.Components)
            +" page."
        }
        CardsSection(hueState)
        ButtonsSection(hueState)
        PillsSection(hueState)
        DialogsSection(hueState)
        SheetsSection(hueState)
        ComboBoxSection(hueState)
        SwitchSection(hueState)
        CornersSection()
        InteractionSection()
        Spacer(Modifier.height(TabotaboTheme.dimensions.spacing.xl))
    }
}

// ---------------------------------------------------------------- Cards

@Composable
private fun CardsSection(hueState: HueState) {
    SubSection(title = { FocusedText("Cards") }) {
        Paragraph {
            +"A card is the surface color with a 1dp outline and 16dp corners. Highlighting one turns the "
            +"outline primary and makes it slightly thicker."
        }
        SpecTable(
            headers = listOf("State", "Fill", "Outline"),
            rows = listOf(
                listOf("Resting", "surface", "outline, 1dp"),
                listOf("Highlighted", "surface", "primary, 2dp"),
            ),
            weights = listOf(1f, 1f, 1.2f),
        )
        Spacer(Modifier.height(TabotaboTheme.dimensions.spacing.m))
        CodeHint("highlight: outline to primary · width 1dp to 2dp   // both over 250 ms")
        ThemePreview(hueState) {
            var highlighted by remember { mutableStateOf(true) }
            TabotaboCard(Modifier.fillMaxWidth()) {
                Text("Resting card", color = TabotaboTheme.colors.accent, style = TabotaboTheme.typography.labelLarge)
                Subtitle("Surface fill, soft outline.", maxLines = Int.MAX_VALUE)
            }
            TabotaboCard(Modifier.fillMaxWidth(), highlighted = highlighted, onClick = { highlighted = !highlighted }) {
                Text(
                    if (highlighted) "Highlighted card" else "Tap to highlight",
                    color = TabotaboTheme.colors.accent,
                    style = TabotaboTheme.typography.labelLarge,
                )
                Subtitle("Primary outline. Tap to switch.", maxLines = Int.MAX_VALUE)
            }
        }
    }
}

// ---------------------------------------------------------------- Buttons

@Composable
private fun ButtonsSection(hueState: HueState) {
    SubSection(title = { FocusedText("Buttons") }) {
        Paragraph {
            +"Buttons are outlined cards too: the fill is always the surface color, and the button's role sets the "
            +"outline and label. They are full width within the margins and stack vertically; labels never wrap."
        }
        SpecTable(
            headers = listOf("Button", "Outline", "Label"),
            rows = listOf(
                listOf("Primary", "primary", "primary, Bold"),
                listOf("Secondary", "outlineStrong (3:1)", "accent, Bold"),
                listOf("Disabled", "disabled", "disabled"),
                listOf("Icon action", "none", "primary"),
            ),
            weights = listOf(1f, 1.3f, 1.2f),
        )
        SpecTable(
            headers = listOf("Size", "Value"),
            rows = listOf(
                listOf("Corners", "32dp, so a one-line button has fully round ends"),
                listOf("Outline", "1dp"),
                listOf("Height", "at least 48dp"),
                listOf("Padding", "16dp across, 12dp down"),
                listOf("Icon", "16dp, 8dp from the label"),
                listOf("Icon action", "48dp round touch area, no card"),
                listOf("Stack", "12dp apart; on the web at most 512dp wide"),
            ),
            weights = listOf(1f, 2f),
        )
        ThemePreview(hueState) {
            ActionStack {
                PrimaryButton("Continue", onClick = {})
                SecondaryButton("Not now", onClick = {})
                SecondaryButton("Unavailable", onClick = {}, enabled = false)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconAction(onClick = {}, contentDescription = "More information") { InfoIcon() }
                Spacer(Modifier.width(TabotaboTheme.dimensions.spacing.s))
                Subtitle("A bare icon action: no card, primary stroke.", maxLines = Int.MAX_VALUE)
            }
        }
    }
}

// ---------------------------------------------------------------- Pills and tags

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PillsSection(hueState: HueState) {
    SubSection(title = { UnfocusedText("Pills and"); FocusedText("tags") }) {
        Paragraph {
            +"Pills pick one of two or three options, side by side at equal widths. The selected one is outlined in "
            +"primary. Tags only label things, so they must never look tappable."
        }
        SpecTable(
            headers = listOf("Element", "Outline", "Label"),
            rows = listOf(
                listOf("Pill, unselected", "outlineStrong, 1dp", "muted, Bold"),
                listOf("Pill, selected", "primary, 2dp", "primary, Bold"),
                listOf("Pill, disabled", "as its state", "disabled"),
                listOf("Tag", "its color (muted by default), 1dp", "same color, small Bold"),
            ),
            weights = listOf(1.2f, 1.6f, 1.2f),
        )
        ThemePreview(hueState) {
            val options = listOf("Daily", "Weekly", "Monthly")
            var period by remember { mutableStateOf(options[1]) }
            SelectablePillRow(options, period, { period = it }, label = { it })
            Row(horizontalArrangement = Arrangement.spacedBy(TabotaboTheme.dimensions.spacing.s)) {
                SelectablePill("Locked", selected = false, onClick = {}, enabled = false, modifier = Modifier.weight(1f))
                SelectablePill("Locked", selected = true, onClick = {}, enabled = false, modifier = Modifier.weight(1f))
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(TabotaboTheme.dimensions.spacing.s),
                verticalArrangement = Arrangement.spacedBy(TabotaboTheme.dimensions.spacing.s),
            ) {
                Tag("Beta")
                Tag("New", color = TabotaboTheme.colors.primary)
                Tag("Shared", color = TabotaboTheme.colors.distinct(1))
            }
        }
    }
}

// ---------------------------------------------------------------- Dialogs

@Composable
private fun DialogsSection(hueState: HueState) {
    SubSection(title = { FocusedText("Dialogs") }) {
        Paragraph {
            +"A dialog is an outlined surface over a scrim (the background at 60%). Its title follows the headline "
            +"rule, left-aligned, and its actions are text in the primary color."
        }
        SpecTable(
            headers = listOf("Part", "Style"),
            rows = listOf(
                listOf("Surface", "surface fill, outline 1dp, 16dp corners, 24dp padding"),
                listOf("Title", "Light + Bold, left-aligned"),
                listOf("Actions", "primary text, Bold, aligned to the end"),
                listOf("Behind it", "scrim: the background at 60% opacity"),
            ),
            weights = listOf(1f, 3f),
        )
        ThemePreview(hueState) {
            var open by remember { mutableStateOf(false) }
            SecondaryButton("Open a dialog", onClick = { open = true }, modifier = Modifier.widthIn(max = 256.dp))
            if (open) {
                TabotaboDialog(
                    onDismissRequest = { open = false },
                    confirmText = "View list",
                    onConfirm = { open = false },
                    dismissText = "Close",
                    title = { UnfocusedText("Changes"); FocusedText("saved") },
                ) {
                    Subtitle("Your packing list is up to date on every device.", maxLines = Int.MAX_VALUE)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Bottom sheets

@Composable
private fun SheetsSection(hueState: HueState) {
    SubSection(title = { UnfocusedText("Bottom"); FocusedText("sheets") }) {
        Paragraph {
            +"A sheet does a dialog's job from the bottom edge, within reach of a thumb. Use one to ask, to tell, or to "
            +"offer a list of options. An option is a full-width button that lights up in primary, with a tick, when picked."
        }
        SpecTable(
            headers = listOf("Part", "Style"),
            rows = listOf(
                listOf("Surface", "surface fill, outline 1dp on the top and sides, 16dp top corners, 24dp padding"),
                listOf("Icon", "optional, primary, above the title"),
                listOf("Title", "Light + Bold, left-aligned"),
                listOf("Option", "surface fill, outlineStrong 1dp, accent label"),
                listOf("Option, selected", "primary outline 2dp, primary label and tick"),
                listOf("Width", "at most 512dp"),
                listOf("Behind it", "scrim: the background at 60% opacity"),
            ),
            weights = listOf(1f, 3f),
        )
        ThemePreview(hueState) {
            var city by remember { mutableStateOf("Lisbon") }
            listOf("Lisbon", "Porto").forEach { TabotaboOptionItem(it, selected = it == city, onClick = { city = it }) }
            SheetsDemo()
        }
    }
}

// ---------------------------------------------------------------- Combo box

@Composable
private fun ComboBoxSection(hueState: HueState) {
    SubSection(title = { UnfocusedText("Combo"); FocusedText("boxes") }) {
        Paragraph {
            +"A combo box shows a setting's value and opens a sheet to change it. The value is the one place with a "
            +"tinted fill instead of an outline, so it reads as an answer, not as one more button."
        }
        SpecTable(
            headers = listOf("Part", "Style"),
            rows = listOf(
                listOf("Value", "primaryMuted fill, onPrimaryMuted Medium label, takes the free width"),
                listOf("Edit button", "round, outlineStrong 1dp, as tall as the value"),
                listOf("Gap", "8dp"),
                listOf("Sheet", "the options, with a close button unless a pick closes it"),
            ),
            weights = listOf(1f, 3f),
        )
        ThemePreview(hueState) { ComboBoxDemo() }
    }
}

// ---------------------------------------------------------------- Switch

@Composable
private fun SwitchSection(hueState: HueState) {
    SubSection(title = { FocusedText("Switches") }) {
        Paragraph {
            +"A switch is a combo box with only two values, so it needs no sheet: tapping either part toggles it. The text "
            +"says which state it is in, so color is never the only sign."
        }
        SpecTable(
            headers = listOf("Part", "Style"),
            rows = listOf(
                listOf("Text", "as a combo box's value, in both states"),
                listOf("Power button, off", "outlineStrong 1dp, accent icon"),
                listOf("Power button, on", "primary outline 2dp, primary icon"),
                listOf("Disabled", "faded fill; text, outline and icon in disabled"),
            ),
            weights = listOf(1f, 2f),
        )
        ThemePreview(hueState) { SwitchDemo() }
    }
}

// ---------------------------------------------------------------- Corners

@Composable
private fun CornersSection() {
    SubSection(title = { UnfocusedText("Two"); FocusedText("corner radii") }) {
        Paragraph {
            +"What you press is rounder than what holds it. Both radii are theme tokens, so an app can change either one "
            +"in a single place."
        }
        SpecTable(
            headers = listOf("Token", "Default", "Used by"),
            rows = listOf(
                listOf("buttonCorner", "32dp", "Buttons, options, combo boxes, switches, dialog actions"),
                listOf("cardCorner", "16dp", "Cards, dialogs, the top of bottom sheets"),
                listOf("None", "Fully round", "Pills, tags, icon actions"),
            ),
            weights = listOf(1f, 1f, 2f),
        )
    }
}

// ---------------------------------------------------------------- Interaction

@Composable
private fun InteractionSection() {
    SubSection(title = { UnfocusedText("Hover, focus and"); FocusedText("press") }) {
        Paragraph {
            +"There are no custom hover or focus styles. Every tappable surface uses Material's ripple in its content "
            +"color, which also shows hover and keyboard focus on desktop and the web. Try hovering or tabbing through "
            +"the previews above. Anything tappable shows it: a primary label, a primary outline, or an icon."
        }
    }
}
