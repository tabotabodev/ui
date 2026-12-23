package com.tabotabo.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.tabotabo.ui.button.SecondaryButton
import com.tabotabo.ui.button.ShuffleIcon
import com.tabotabo.ui.button.TabotaboIconButton
import com.tabotabo.ui.button.matchRowHeight
import com.tabotabo.ui.color.HueState
import com.tabotabo.ui.surface.TabotaboComboBox
import com.tabotabo.ui.text.Subtitle
import com.tabotabo.ui.theme.TabotaboTheme

/**
 * Appearance picker: a titled [TabotaboComboBox] with a plain-language description and, on the same
 * line, a button that shuffles the colors. Picking an option applies it right away, behind the open
 * sheet. The options are the consumer's own type (e.g. their `Light / Dark / System` enum), so the
 * library never defines or resolves a "System" value.
 *
 * @param options Choices to show, in order.
 * @param selected Currently selected option.
 * @param onSelect Called with the tapped option; the consumer persists it and maps it to
 *   `TabotaboTheme`'s `darkTheme`.
 * @param label Display text for each option.
 * @param title Heading of the setting and of the sheet that lists the options.
 * @param hueState Re-rolled by the shuffle button; null leaves the button out.
 * @param closeText Label of the sheet's close button.
 * @param editContentDescription What tapping the value does, for accessibility services.
 * @param shuffleContentDescription What the shuffle button does, for accessibility services.
 */
@Composable
public fun <T> AppearanceSetting(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    hueState: HueState? = null,
    closeText: String = "Close",
    editContentDescription: String = "Edit",
    shuffleContentDescription: String = "Shuffle colors",
) {
    SettingsSection(title = title, description = description, modifier = modifier) {
        Row(
            modifier = Modifier.height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(TabotaboTheme.dimensions.spacing.s),
        ) {
            TabotaboComboBox(
                options = options,
                selected = selected,
                onSelect = onSelect,
                label = label,
                modifier = Modifier.weight(1f),
                closeText = closeText,
                editContentDescription = editContentDescription,
            ) { FocusedText(title) }
            if (hueState != null) {
                ShuffleColorsIconButton(hueState, Modifier.matchRowHeight(), shuffleContentDescription)
            }
        }
    }
}

/** Icon-only [ShuffleColorsButton], for tight spots such as beside a [TabotaboComboBox]. */
@Composable
public fun ShuffleColorsIconButton(
    hueState: HueState,
    modifier: Modifier = Modifier,
    contentDescription: String = "Shuffle colors",
) {
    TabotaboIconButton(onClick = { hueState.shuffle() }, contentDescription = contentDescription, modifier = modifier) { ShuffleIcon() }
}

/** Secondary button that re-rolls the session hue via [HueState.shuffle]. */
@Composable
public fun ShuffleColorsButton(
    hueState: HueState,
    modifier: Modifier = Modifier,
    text: String = "Shuffle colors",
) {
    SecondaryButton(text = text, onClick = { hueState.shuffle() }, modifier = modifier)
}

/** Titled settings section with an optional muted [description] above its [content]. */
@Composable
public fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = TabotaboTheme.dimensions.spacing
    Column(modifier = modifier.fillMaxWidth()) {
        Text(text = title, color = TabotaboTheme.colors.accent, style = TabotaboTheme.typography.labelLarge)
        if (description != null) {
            Spacer(Modifier.height(spacing.xs))
            Subtitle(text = description, maxLines = Int.MAX_VALUE)
        }
        Spacer(Modifier.height(spacing.m))
        content()
    }
}
