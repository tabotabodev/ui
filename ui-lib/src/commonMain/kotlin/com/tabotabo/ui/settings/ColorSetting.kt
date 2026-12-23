package com.tabotabo.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.tabotabo.ui.button.matchRowHeight
import com.tabotabo.ui.color.ColorChoice
import com.tabotabo.ui.color.Hue
import com.tabotabo.ui.color.HueState
import com.tabotabo.ui.surface.TabotaboComboBox
import com.tabotabo.ui.theme.TabotaboTheme
import kotlin.math.roundToInt

/** The last angle on the [HueSlider]; 360° is 0° again. */
private const val LAST_DEGREE = 359f

/** The color wheel in 30° steps, for the [HueSlider]'s track. */
private val ColorWheel = List(13) { Color.hsl(it * 30f % 360f, saturation = 0.85f, lightness = 0.5f) }

/**
 * Every text of a [ColorSetting], to translate or reword.
 *
 * @property title Heading of the setting and of the sheet that lists the options.
 * @property description Plain-language explanation under the title; omitted when null.
 * @property random Name of [ColorChoice.Random].
 * @property custom Name of [ColorChoice.Custom].
 * @property edit What tapping the current choice does, for accessibility services.
 * @property shuffle What the shuffle button does, for accessibility services.
 * @property slider What the slider sets, for accessibility services.
 */
@Immutable
public data class ColorSettingLabels(
    val title: String = "Color",
    val description: String? = "A new color every launch, or one you choose.",
    val random: String = "Random",
    val custom: String = "My choice",
    val edit: String = "Edit color",
    val shuffle: String = "Shuffle colors",
    val slider: String = "Hue",
) {
    /** Display text of [choice]. */
    internal fun nameOf(choice: ColorChoice): String = when (choice) {
        ColorChoice.Random -> random
        is ColorChoice.Custom -> custom
        is ColorChoice.Fixed -> choice.label
    }
}

/**
 * Color picker: a [TabotaboComboBox] with "Random", "My choice" and the app's own [options], a
 * shuffle button beside it, and a [HueSlider] below. Every change recolors the app right away.
 *
 * Touching the slider switches to "My choice", and shuffling switches back to "Random". Picking "My
 * choice" from the list keeps the current color, so a random one can be kept.
 *
 * **Saving the choice is the app's job.** The library reports it to [onChoiceChange] and forgets it
 * when the app closes. Hand the saved one back with `rememberHueState(savedChoice)`.
 *
 * @param hueState The state the app's `TabotaboTheme` uses.
 * @param options Colors the app adds to the list, e.g. `ColorChoice.Fixed("brand", brandColor.toHue(), "Brand")`.
 * @param onChoiceChange Called with the new choice to save after each pick and shuffle, and once a
 *   slider drag ends. Changes made elsewhere, e.g. by a [ShuffleColorsButton], only show in [HueState.choice].
 * @param labels Every text of the setting except [closeText].
 * @param closeText Label of the sheet's close button.
 */
@Composable
public fun ColorSetting(
    hueState: HueState,
    modifier: Modifier = Modifier,
    options: List<ColorChoice.Fixed> = emptyList(),
    onChoiceChange: (ColorChoice) -> Unit = {},
    labels: ColorSettingLabels = ColorSettingLabels(),
    closeText: String = "Close",
) {
    val spacing = TabotaboTheme.dimensions.spacing
    val choice = hueState.choice
    SettingsSection(title = labels.title, description = labels.description, modifier = modifier) {
        Row(modifier = Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
            TabotaboComboBox(
                options = listOf(ColorChoice.Random, ColorChoice.Custom(hueState.hue)) + options,
                // Matched by id, so a restored option is still highlighted when its color has changed since.
                selected = options.firstOrNull { it.id == (choice as? ColorChoice.Fixed)?.id } ?: choice,
                onSelect = { picked ->
                    if (picked != hueState.choice) {
                        hueState.select(picked)
                        onChoiceChange(hueState.choice)
                    }
                },
                label = labels::nameOf,
                modifier = Modifier.weight(1f),
                closeText = closeText,
                editContentDescription = labels.edit,
            ) { FocusedText(labels.title) }
            ShuffleColorsIconButton(hueState, Modifier.matchRowHeight(), labels.shuffle) { onChoiceChange(hueState.choice) }
        }
        Spacer(Modifier.height(spacing.s))
        HueSlider(
            hue = hueState.hue,
            onHueChange = { hueState.hue = it },
            onHueChangeFinished = {
                hueState.hue = hueState.hue // A tap that didn't move the thumb still picks the color under it.
                onChoiceChange(hueState.choice)
            },
            contentDescription = labels.slider,
        )
    }
}

/**
 * Slider over the color wheel that picks a [hue], and follows it when it changes elsewhere.
 *
 * @param onHueChange Called continuously while dragging.
 * @param onHueChangeFinished Called once when a drag, tap or key press ends; a good time to save.
 * @param contentDescription What the slider sets, for accessibility services.
 */
@Composable
public fun HueSlider(
    hue: Hue,
    onHueChange: (Hue) -> Unit,
    modifier: Modifier = Modifier,
    onHueChangeFinished: () -> Unit = {},
    contentDescription: String = "Hue",
) {
    val state = remember { SliderState(hue.degrees, trackRange = 0f..LAST_DEGREE) }
    state.value = hue.degrees // rememberSliderState would keep the first hue and miss later changes.
    Slider(
        state = state,
        onValueChange = { onHueChange(Hue(it)) },
        onValueChangeFinished = onHueChangeFinished,
        modifier = modifier.fillMaxWidth().semantics {
            this.contentDescription = contentDescription
            stateDescription = "${hue.degrees.roundToInt()}°"
        },
        colors = SliderDefaults.colors(thumbColor = TabotaboTheme.colors.primary),
        track = { ColorWheelTrack() },
    )
}

/** The [HueSlider]'s track: the whole color wheel, so the thumb sits on the hue it picks, in either reading direction. */
@Composable
private fun ColorWheelTrack() {
    val wheel = if (LocalLayoutDirection.current == LayoutDirection.Rtl) ColorWheel.reversed() else ColorWheel
    Box(Modifier.fillMaxWidth().height(8.dp).background(Brush.horizontalGradient(wheel), CircleShape))
}
