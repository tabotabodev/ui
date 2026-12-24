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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.tabotabo.ui.button.EditIcon
import com.tabotabo.ui.button.TabotaboButtonDefaults
import com.tabotabo.ui.button.TabotaboIconButton
import com.tabotabo.ui.button.matchRowHeight
import com.tabotabo.ui.text.EmphasisTextScope
import com.tabotabo.ui.theme.TabotaboTheme
import com.tabotabo.ui.typography.buttonLabel

/** Alpha of the value's fill in a disabled combo box: faded, but still visible on a card. */
private const val DISABLED_FILL_ALPHA = 0.5f

/**
 * Shows the current value on a muted primary surface, with an edit button beside it. Tapping either
 * opens a [TabotaboBottomSheetSingleOptionSelector] to change it. The control fills the width it is
 * given.
 *
 * Tapping an option calls [onSelect] right away, so the change can be seen behind the open sheet.
 *
 * @param selected The current value, or null to show [placeholder].
 * @param label Display text for each option, in the control and in the sheet.
 * @param placeholder Shown while nothing is selected.
 * @param icon Drawn above the sheet's title; omitted when null.
 * @param optionIcon Icon of each option in the sheet; omitted when null.
 * @param dismissOnOptionSelection When true, picking an option closes the sheet, which then has no
 *   close button. When false, the sheet stays open until its close button is tapped.
 * @param closeText Label of the sheet's close button.
 * @param editContentDescription What tapping the control does, for accessibility services.
 * @param title Title of the sheet.
 */
@Composable
public fun <T> TabotaboComboBox(
    options: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: String = "None",
    icon: (@Composable () -> Unit)? = null,
    optionIcon: (@Composable (T) -> Unit)? = null,
    dismissOnOptionSelection: Boolean = false,
    closeText: String = "Close",
    editContentDescription: String = "Edit",
    title: EmphasisTextScope.() -> Unit,
) {
    ComboBoxLayout(
        value = selected?.let(label) ?: placeholder,
        enabled = enabled,
        editContentDescription = editContentDescription,
        modifier = modifier,
    ) { close ->
        TabotaboBottomSheetSingleOptionSelector(
            onDismissRequest = close,
            options = options,
            selected = selected,
            onSelect = onSelect,
            label = label,
            icon = icon,
            optionIcon = optionIcon,
            dismissOnOptionSelection = dismissOnOptionSelection,
            closeText = closeText.takeUnless { dismissOnOptionSelection },
            title = title,
        )
    }
}

/**
 * The [TabotaboComboBox] for any number of values: it shows them separated by commas, in the order
 * of [options], and opens a [TabotaboBottomSheetMultipleOptionSelector] to change them. The sheet
 * always stays open until its close button is tapped.
 *
 * @param selected The current values; when empty, [placeholder] is shown.
 * @param onSelectionChange Called with the new selection after each tap.
 * @param label Display text for each option, in the control and in the sheet.
 * @param placeholder Shown while nothing is selected.
 * @param icon Drawn above the sheet's title; omitted when null.
 * @param optionIcon Icon of each option in the sheet; omitted when null.
 * @param closeText Label of the sheet's close button.
 * @param editContentDescription What tapping the control does, for accessibility services.
 * @param title Title of the sheet.
 */
@Composable
public fun <T> TabotaboComboBox(
    options: List<T>,
    selected: Set<T>,
    onSelectionChange: (Set<T>) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: String = "None",
    icon: (@Composable () -> Unit)? = null,
    optionIcon: (@Composable (T) -> Unit)? = null,
    closeText: String = "Close",
    editContentDescription: String = "Edit",
    title: EmphasisTextScope.() -> Unit,
) {
    ComboBoxLayout(
        value = options.filter { it in selected }.joinToString { label(it) }.ifEmpty { placeholder },
        enabled = enabled,
        editContentDescription = editContentDescription,
        modifier = modifier,
    ) { close ->
        TabotaboBottomSheetMultipleOptionSelector(
            onDismissRequest = close,
            options = options,
            selected = selected,
            onSelectionChange = onSelectionChange,
            label = label,
            icon = icon,
            optionIcon = optionIcon,
            closeText = closeText,
            title = title,
        )
    }
}

/**
 * The body of both combo boxes: the [value] in Medium weight and the edit button, always equally tall,
 * and the [sheet] that either one opens. The sheet gets a `close` callback for its `onDismissRequest`.
 */
@Composable
private fun ComboBoxLayout(
    value: String,
    enabled: Boolean,
    editContentDescription: String,
    modifier: Modifier,
    sheet: @Composable (close: () -> Unit) -> Unit,
) {
    val colors = TabotaboTheme.colors
    val contentColor = if (enabled) colors.onPrimaryMuted else colors.disabled
    var open by rememberSaveable { mutableStateOf(false) }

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
                .clickable(
                    interactionSource = null,
                    indication = ripple(color = contentColor),
                    enabled = enabled,
                    onClickLabel = editContentDescription,
                    role = Role.DropdownList,
                    onClick = { open = true },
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
        TabotaboIconButton(
            onClick = { open = true },
            contentDescription = editContentDescription,
            modifier = Modifier.matchRowHeight(),
            enabled = enabled,
        ) { EditIcon() }
    }

    if (open) sheet { open = false }
}
