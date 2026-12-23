package com.tabotabo.ui.surface

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.tabotabo.ui.button.CheckIcon
import com.tabotabo.ui.button.TabotaboButtonDefaults
import com.tabotabo.ui.motion.PopInContent
import com.tabotabo.ui.theme.TabotaboTheme
import com.tabotabo.ui.typography.buttonLabel

/**
 * One option of a list, as a full-width button: an optional [icon] and [text] on the left, and a
 * tick on the right while [selected]. Selecting it highlights the outline, label and icon in
 * primary. The tick's space is always reserved, so selecting never shifts the label.
 *
 * @param role How accessibility services announce the option: [Role.RadioButton] when one option can
 *   be picked, [Role.Checkbox] when several can.
 * @param icon Drawn at the button icon size and tinted through `LocalContentColor`.
 */
@Composable
public fun TabotaboOptionItem(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    role: Role = Role.RadioButton,
    icon: (@Composable () -> Unit)? = null,
) {
    val colors = TabotaboTheme.colors
    val dimensions = TabotaboTheme.dimensions
    val millis = TabotaboTheme.motion.highlightMillis
    val outline by animateColorAsState(
        when {
            !enabled -> colors.disabled
            selected -> colors.primary
            else -> colors.outlineStrong
        },
        tween(millis),
        label = "optionOutline",
    )
    val outlineWidth by animateDpAsState(
        if (selected) dimensions.highlightOutlineWidth else dimensions.outlineWidth, tween(millis), label = "optionOutlineWidth",
    )
    val contentColor by animateColorAsState(
        when {
            !enabled -> colors.disabled
            selected -> colors.primary
            else -> colors.accent
        },
        tween(millis),
        label = "optionContent",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = TabotaboButtonDefaults.MinHeight)
            .outlined(outline, outlineWidth, TabotaboButtonDefaults.Shape, fill = colors.surface)
            .then(
                if (role == Role.Checkbox) {
                    Modifier.toggleable(value = selected, enabled = enabled, role = role, onValueChange = { onClick() })
                } else {
                    Modifier.selectable(selected = selected, enabled = enabled, role = role, onClick = onClick)
                },
            )
            .padding(TabotaboButtonDefaults.ContentPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            if (icon != null) {
                Box(Modifier.size(TabotaboButtonDefaults.IconSize), contentAlignment = Alignment.Center) { icon() }
                Spacer(Modifier.width(TabotaboButtonDefaults.IconSpacing))
            }
            Text(
                text = text,
                style = TabotaboTheme.typography.buttonLabel,
                maxLines = 1,
                modifier = Modifier.weight(1f).basicMarquee(iterations = Int.MAX_VALUE),
            )
            Spacer(Modifier.width(TabotaboButtonDefaults.IconSpacing))
            PopInContent(targetState = selected, modifier = Modifier.size(TabotaboButtonDefaults.IconSize)) { ticked ->
                if (ticked) CheckIcon(Modifier.size(TabotaboButtonDefaults.IconSize))
            }
        }
    }
}
