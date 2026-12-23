package com.tabotabo.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.tabotabo.ui.button.SecondaryButton
import com.tabotabo.ui.button.ShuffleIcon
import com.tabotabo.ui.button.TabotaboIconButton
import com.tabotabo.ui.color.ColorChoice
import com.tabotabo.ui.color.HueState
import com.tabotabo.ui.surface.TabotaboComboBox
import com.tabotabo.ui.text.Subtitle
import com.tabotabo.ui.theme.TabotaboTheme

/**
 * Appearance picker: a titled [TabotaboComboBox] with a plain-language description and, when
 * [hueState] is given, a [ColorSetting] below it. Picking an option applies it right away, behind the
 * open sheet. The options are the consumer's own type (e.g. their `Light / Dark / System` enum), so
 * the library never defines or resolves a "System" value.
 *
 * **Saving is the app's job**, for the appearance and for the color. The library reports each choice
 * through [onSelect] and [onColorChoiceChange], and the app passes the saved ones back in: [selected]
 * here, and the color through `rememberHueState(savedChoice)`.
 *
 * @param options Choices to show, in order.
 * @param selected Currently selected option.
 * @param onSelect Called with the tapped option; the app saves it and maps it to `TabotaboTheme`'s
 *   `darkTheme`.
 * @param label Display text for each option.
 * @param title Heading of the setting and of the sheet that lists the options.
 * @param description Plain-language explanation under the [title].
 * @param hueState The state the app's `TabotaboTheme` uses; null leaves the color controls out.
 * @param colorOptions Colors the app adds after "Random" and "My choice", e.g. its brand.
 * @param onColorChoiceChange Called with the new color choice, for the app to save.
 * @param colorLabels Texts of the color controls.
 * @param closeText Label of the sheets' close button.
 * @param editContentDescription What tapping the value does, for accessibility services.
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
    colorOptions: List<ColorChoice.Fixed> = emptyList(),
    onColorChoiceChange: (ColorChoice) -> Unit = {},
    colorLabels: ColorSettingLabels = ColorSettingLabels(),
    closeText: String = "Close",
    editContentDescription: String = "Edit",
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(TabotaboTheme.dimensions.spacing.l)) {
        SettingsSection(title = title, description = description) {
            TabotaboComboBox(
                options = options,
                selected = selected,
                onSelect = onSelect,
                label = label,
                closeText = closeText,
                editContentDescription = editContentDescription,
            ) { FocusedText(title) }
        }
        if (hueState != null) {
            ColorSetting(
                hueState = hueState,
                options = colorOptions,
                onChoiceChange = onColorChoiceChange,
                labels = colorLabels,
                closeText = closeText,
            )
        }
    }
}

/**
 * Icon-only [ShuffleColorsButton], for tight spots such as beside a [TabotaboComboBox].
 *
 * @param hueState The state the app's `TabotaboTheme` uses.
 * @param contentDescription What the button does, for accessibility services.
 * @param onShuffle Called after the shuffle, e.g. to save [HueState.choice], which is now random.
 */
@Composable
public fun ShuffleColorsIconButton(
    hueState: HueState,
    modifier: Modifier = Modifier,
    contentDescription: String = "Shuffle colors",
    onShuffle: () -> Unit = {},
) {
    TabotaboIconButton(
        onClick = {
            hueState.shuffle()
            onShuffle()
        },
        contentDescription = contentDescription,
        modifier = modifier,
    ) { ShuffleIcon() }
}

/**
 * Secondary button that picks a new random hue via [HueState.shuffle].
 *
 * @param hueState The state the app's `TabotaboTheme` uses.
 * @param text Label of the button.
 * @param onShuffle Called after the shuffle, e.g. to save [HueState.choice], which is now random.
 */
@Composable
public fun ShuffleColorsButton(
    hueState: HueState,
    modifier: Modifier = Modifier,
    text: String = "Shuffle colors",
    onShuffle: () -> Unit = {},
) {
    SecondaryButton(
        text = text,
        onClick = {
            hueState.shuffle()
            onShuffle()
        },
        modifier = modifier,
    )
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
