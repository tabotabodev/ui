package com.tabotabo.ui.surface

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import com.tabotabo.ui.button.PowerIcon
import com.tabotabo.ui.button.TabotaboButtonDefaults
import com.tabotabo.ui.button.TabotaboIconButton
import com.tabotabo.ui.theme.TabotaboTheme

/**
 * An on/off control that looks like a [TabotaboComboBox]: [trueText] or [falseText] on a muted primary
 * surface, with a power button beside it. Tapping either toggles it. While [checked], the button's
 * outline and icon are highlighted in primary. The control fills the width it is given.
 *
 * The caller holds the state: update [checked] in [onCheckedChange], and the text and button follow.
 *
 * Accessibility services and keyboard focus see one switch, not a separate power button.
 *
 * @param checked Whether the switch is on.
 * @param onCheckedChange Called with the new state after each tap.
 * @param enabled When false, the whole control is greyed out and ignores taps.
 * @param trueText Shown while [checked].
 * @param falseText Shown while not [checked].
 * @param contentDescription What the switch controls, for accessibility services; when null, they
 *   read the shown text.
 */
@Composable
public fun TabotaboSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trueText: String = "On",
    falseText: String = "Off",
    contentDescription: String? = null,
) {
    val dimensions = TabotaboTheme.dimensions
    val toggle = { onCheckedChange(!checked) }
    val outlineWidth by animateDpAsState(
        if (checked) dimensions.highlightOutlineWidth else dimensions.outlineWidth,
        tween(TabotaboTheme.motion.highlightMillis),
        label = "switchOutlineWidth",
    )

    ValueControl(
        value = if (checked) trueText else falseText,
        enabled = enabled,
        role = Role.Switch,
        onClick = toggle,
        modifier = modifier,
        valueSemantics = {
            toggleableState = ToggleableState(checked)
            if (contentDescription != null) this.contentDescription = contentDescription
        },
    ) { buttonModifier ->
        TabotaboIconButton(
            onClick = toggle,
            contentDescription = null,
            // The value already is the switch; a second one would only repeat it.
            modifier = buttonModifier.focusProperties { canFocus = false }.clearAndSetSemantics {},
            enabled = enabled,
            colors = if (checked) TabotaboButtonDefaults.primaryColors() else TabotaboButtonDefaults.secondaryColors(),
            borderWidth = outlineWidth,
        ) { PowerIcon() }
    }
}
