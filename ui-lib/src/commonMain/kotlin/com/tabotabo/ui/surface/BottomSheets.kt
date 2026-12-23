package com.tabotabo.ui.surface

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tabotabo.ui.button.ActionStack
import com.tabotabo.ui.button.PrimaryButton
import com.tabotabo.ui.button.SecondaryButton
import com.tabotabo.ui.text.EmphasisText
import com.tabotabo.ui.text.EmphasisTextScope
import com.tabotabo.ui.text.Subtitle
import com.tabotabo.ui.theme.TabotaboTheme
import com.tabotabo.ui.typography.EmphasisWeights
import kotlinx.coroutines.launch

/** Width cap of a sheet on wide screens. */
private val SheetMaxWidth = 512.dp

/** Motion scheme that makes Material's sheet and scrim jump to their end state, for reduced motion. */
private object InstantMotionScheme : MotionScheme {
    override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = snap()
}

/**
 * Outlined sheet that slides up over a scrim. Use it like a dialog: compose it to show it, and
 * remove it from composition in [onDismissRequest].
 *
 * Swiping down, tapping the scrim and going back slide the sheet away, then call
 * [onDismissRequest]. To close it the same way from inside, call the `dismiss` passed to [content];
 * removing the sheet directly skips the slide.
 *
 * @param onDismissRequest Called once the sheet has slid away.
 * @param scrollable Whether the sheet scrolls [content] that is taller than the screen. Pass false
 *   when the content scrolls by itself, such as a `LazyColumn`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun TabotaboBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    scrollable: Boolean = true,
    content: @Composable ColumnScope.(dismiss: () -> Unit) -> Unit,
) {
    val colors = TabotaboTheme.colors
    val dimensions = TabotaboTheme.dimensions
    val padding = dimensions.spacing.xl
    val state = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val scope = rememberCoroutineScope()
    // The slide outlives the click that started it, so call whichever callback is current by then.
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)
    val dismiss: () -> Unit = {
        scope.launch {
            state.hide()
            currentOnDismissRequest()
        }
    }

    MaterialTheme(motionScheme = if (TabotaboTheme.motion.enabled) MaterialTheme.motionScheme else InstantMotionScheme) {
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            sheetState = state,
            sheetMaxWidth = SheetMaxWidth,
            shape = RoundedCornerShape(topStart = dimensions.cardCorner, topEnd = dimensions.cardCorner),
            containerColor = colors.surface,
            contentColor = colors.accent,
            scrimColor = MaterialTheme.colorScheme.scrim,
            // The handle and insets are applied below instead, so the outline can enclose both.
            dragHandle = null,
            contentWindowInsets = { WindowInsets(0) },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .sheetOutline(colors.outline, dimensions.outlineWidth, dimensions.cardCorner)
                    .windowInsetsPadding(BottomSheetDefaults.modalWindowInsets),
            ) {
                BottomSheetDefaults.DragHandle(
                    modifier = Modifier.align(Alignment.CenterHorizontally).semantics {
                        dismiss {
                            dismiss()
                            true
                        }
                    },
                    color = colors.outlineStrong,
                )
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                        .padding(start = padding, end = padding, bottom = padding),
                ) {
                    content(dismiss)
                }
            }
        }
    }
}

/**
 * Sheet that asks for a decision: an optional [icon], an emphasis [title], a [description] and the
 * [buttons] that answer it.
 *
 * @param icon Drawn above the title at its own size, tinted primary through `LocalContentColor`.
 * @param buttons Stacked full width, as in an [ActionStack]. Call the given `dismiss` to slide the
 *   sheet away, e.g. `PrimaryButton("Delete", onClick = { delete(); dismiss() })`.
 */
@Composable
public fun TabotaboBottomSheetAlert(
    onDismissRequest: () -> Unit,
    description: String,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    title: EmphasisTextScope.() -> Unit,
    buttons: @Composable ColumnScope.(dismiss: () -> Unit) -> Unit,
) {
    TabotaboBottomSheet(onDismissRequest = onDismissRequest, modifier = modifier) { dismiss ->
        SheetHeading(icon, title, description)
        Spacer(Modifier.height(TabotaboTheme.dimensions.spacing.xl))
        ActionStack { buttons(dismiss) }
    }
}

/**
 * Sheet that tells the user something: an optional [icon], an emphasis [title], a [description] and
 * a single button that slides the sheet away.
 *
 * @param icon Drawn above the title at its own size, tinted primary through `LocalContentColor`.
 * @param okText Label of the button.
 */
@Composable
public fun TabotaboBottomSheetMessage(
    onDismissRequest: () -> Unit,
    description: String,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    okText: String = "OK",
    title: EmphasisTextScope.() -> Unit,
) {
    TabotaboBottomSheetAlert(onDismissRequest, description, modifier, icon, title) { dismiss ->
        PrimaryButton(text = okText, onClick = dismiss)
    }
}

/**
 * Sheet that picks one of [options], each shown as a [TabotaboOptionItem], under an optional [icon]
 * and an emphasis [title].
 *
 * @param selected The highlighted option, or null when nothing is picked yet.
 * @param onSelect Called with the tapped option.
 * @param label Display text for each option.
 * @param icon Drawn above the title at its own size, tinted primary through `LocalContentColor`.
 * @param optionIcon Icon of each option; omitted when null.
 * @param dismissOnOptionSelection Whether picking an option also slides the sheet away.
 * @param closeText Label of a button pinned below the options that slides the sheet away; omitted when null.
 */
@Composable
public fun <T> TabotaboBottomSheetSingleOptionSelector(
    onDismissRequest: () -> Unit,
    options: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    optionIcon: (@Composable (T) -> Unit)? = null,
    dismissOnOptionSelection: Boolean = true,
    closeText: String? = null,
    title: EmphasisTextScope.() -> Unit,
) {
    SelectorSheet(onDismissRequest, modifier, closeText) { dismiss ->
        SheetHeading(icon, title)
        OptionList(
            options = options,
            isSelected = { it == selected },
            onClick = { option ->
                onSelect(option)
                if (dismissOnOptionSelection) dismiss()
            },
            label = label,
            optionIcon = optionIcon,
            role = Role.RadioButton,
            modifier = Modifier.selectableGroup(),
        )
    }
}

/**
 * Sheet that picks any number of [options], each shown as a [TabotaboOptionItem], under an optional
 * [icon] and an emphasis [title]. Tapping an option toggles it and keeps the sheet open.
 *
 * @param selected The highlighted options.
 * @param onSelectionChange Called with the new selection after each tap.
 * @param label Display text for each option.
 * @param icon Drawn above the title at its own size, tinted primary through `LocalContentColor`.
 * @param optionIcon Icon of each option; omitted when null.
 * @param closeText Label of a button pinned below the options that slides the sheet away; omitted when null.
 */
@Composable
public fun <T> TabotaboBottomSheetMultipleOptionSelector(
    onDismissRequest: () -> Unit,
    options: List<T>,
    selected: Set<T>,
    onSelectionChange: (Set<T>) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    optionIcon: (@Composable (T) -> Unit)? = null,
    closeText: String? = null,
    title: EmphasisTextScope.() -> Unit,
) {
    SelectorSheet(onDismissRequest, modifier, closeText) {
        SheetHeading(icon, title)
        OptionList(
            options = options,
            isSelected = { it in selected },
            onClick = { onSelectionChange(if (it in selected) selected - it else selected + it) },
            label = label,
            optionIcon = optionIcon,
            role = Role.Checkbox,
        )
    }
}

/** The body of both selectors: scrolling [content], with a close button pinned below it when [closeText] is set. */
@Composable
private fun SelectorSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier,
    closeText: String?,
    content: @Composable ColumnScope.(dismiss: () -> Unit) -> Unit,
) {
    TabotaboBottomSheet(onDismissRequest = onDismissRequest, modifier = modifier, scrollable = closeText == null) { dismiss ->
        if (closeText == null) {
            content(dismiss)
        } else {
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) { content(dismiss) }
            Spacer(Modifier.height(TabotaboTheme.dimensions.spacing.l))
            ActionStack { SecondaryButton(text = closeText, onClick = dismiss) }
        }
    }
}

/** The top of a sheet: an optional primary-tinted [icon], the emphasis [title] and an optional [description]. */
@Composable
private fun SheetHeading(
    icon: (@Composable () -> Unit)?,
    title: EmphasisTextScope.() -> Unit,
    description: String? = null,
) {
    val spacing = TabotaboTheme.dimensions.spacing
    Column {
        if (icon != null) {
            CompositionLocalProvider(LocalContentColor provides TabotaboTheme.colors.primary, content = icon)
            Spacer(Modifier.height(spacing.m))
        }
        EmphasisText(style = TabotaboTheme.typography.headlineSmall, weights = EmphasisWeights.Title, content = title)
        if (description != null) {
            Spacer(Modifier.height(spacing.m))
            Subtitle(text = description, maxLines = Int.MAX_VALUE)
        }
    }
}

/** The [TabotaboOptionItem]s of a selector sheet, one per entry of [options], below its heading. */
@Composable
private fun <T> OptionList(
    options: List<T>,
    isSelected: (T) -> Boolean,
    onClick: (T) -> Unit,
    label: (T) -> String,
    optionIcon: (@Composable (T) -> Unit)?,
    role: Role,
    modifier: Modifier = Modifier,
) {
    val spacing = TabotaboTheme.dimensions.spacing
    Column(modifier = modifier.padding(top = spacing.l), verticalArrangement = Arrangement.spacedBy(spacing.s)) {
        options.forEach { option ->
            TabotaboOptionItem(
                text = label(option),
                selected = isSelected(option),
                onClick = { onClick(option) },
                role = role,
                icon = optionIcon?.let { icon -> { icon(option) } },
            )
        }
    }
}

/**
 * Outlines a sheet's top and sides. The stroke continues past the bottom edge, where the sheet clips
 * it, so no line is drawn along the bottom of the screen.
 */
private fun Modifier.sheetOutline(color: Color, width: Dp, corner: Dp): Modifier = drawBehind {
    val stroke = width.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(size.width - stroke, size.height * 2),
        cornerRadius = CornerRadius(corner.toPx() - stroke / 2),
        style = Stroke(stroke),
    )
}
