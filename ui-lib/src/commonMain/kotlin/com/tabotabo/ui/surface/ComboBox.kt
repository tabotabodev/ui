package com.tabotabo.ui.surface

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.tabotabo.ui.button.EditIcon
import com.tabotabo.ui.button.TabotaboIconButton
import com.tabotabo.ui.text.EmphasisTextScope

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
 * The body of both combo boxes: a [ValueControl] with an edit button, and the [sheet] that tapping
 * either part opens. The sheet gets a `close` callback for its `onDismissRequest`.
 */
@Composable
private fun ComboBoxLayout(
    value: String,
    enabled: Boolean,
    editContentDescription: String,
    modifier: Modifier,
    sheet: @Composable (close: () -> Unit) -> Unit,
) {
    var open by rememberSaveable { mutableStateOf(false) }

    ValueControl(
        value = value,
        enabled = enabled,
        role = Role.DropdownList,
        onClick = { open = true },
        modifier = modifier,
        onClickLabel = editContentDescription,
    ) { buttonModifier ->
        TabotaboIconButton(
            onClick = { open = true },
            contentDescription = editContentDescription,
            modifier = buttonModifier,
            enabled = enabled,
        ) { EditIcon() }
    }

    if (open) sheet { open = false }
}
