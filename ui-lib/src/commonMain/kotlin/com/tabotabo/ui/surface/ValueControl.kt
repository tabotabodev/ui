package com.tabotabo.ui.surface

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.tabotabo.ui.button.TabotaboButtonDefaults
import com.tabotabo.ui.button.matchRowHeight
import com.tabotabo.ui.theme.TabotaboTheme
import com.tabotabo.ui.typography.buttonLabel

/** Alpha of the value's fill in a disabled control: faded, but still visible on a card. */
private const val DISABLED_FILL_ALPHA = 0.5f

/**
 * The shared body of [TabotaboComboBox] and [TabotaboSwitch]: the [value] in Medium weight on a muted
 * primary surface, with a round [button] beside it. Both are always equally tall.
 *
 * @param role How accessibility services announce the value.
 * @param onClick Called when the value is tapped; the [button] handles its own taps.
 * @param onClickLabel What tapping the value does, for accessibility services.
 * @param valueSemantics More semantics for the value, such as its toggle state.
 * @param button The button; it must apply the modifier it is given, which sizes it to the row.
 */
@Composable
internal fun ValueControl(
    value: String,
    enabled: Boolean,
    role: Role,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onClickLabel: String? = null,
    valueSemantics: SemanticsPropertyReceiver.() -> Unit = {},
    button: @Composable (Modifier) -> Unit,
) {
    val colors = TabotaboTheme.colors
    val contentColor = if (enabled) colors.onPrimaryMuted else colors.disabled

    Row(
        modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(TabotaboTheme.dimensions.spacing.s),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .defaultMinSize(minHeight = TabotaboButtonDefaults.MinHeight)
                .clip(TabotaboButtonDefaults.Shape)
                .background(if (enabled) colors.primaryMuted else colors.primaryMuted.copy(alpha = DISABLED_FILL_ALPHA))
                .semantics(properties = valueSemantics)
                .clickable(
                    interactionSource = null,
                    indication = ripple(color = contentColor),
                    enabled = enabled,
                    onClickLabel = onClickLabel,
                    role = role,
                    onClick = onClick,
                )
                .padding(TabotaboButtonDefaults.ContentPadding),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = value,
                color = contentColor,
                style = TabotaboTheme.typography.buttonLabel.copy(fontWeight = FontWeight.Medium),
                maxLines = 1,
                modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
            )
        }
        button(Modifier.matchRowHeight())
    }
}
