package com.tabotabo.ui.surface

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.height
import com.tabotabo.ui.TestTheme
import kotlin.test.Test
import kotlin.test.assertEquals

private val Sizes = listOf("Small", "Medium", "Large")

/** The part of the combo box that shows the value, as opposed to the same text inside the sheet. */
@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.valueNode() =
    onNode(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.DropdownList))

@OptIn(ExperimentalTestApi::class)
class ComboBoxTest {

    @Test
    fun pickAppliesRightAwayAndTheSheetStaysUntilClosed() = runComposeUiTest {
        var size by mutableStateOf<String?>("Medium")
        setContent {
            TestTheme {
                TabotaboComboBox(options = Sizes, selected = size, onSelect = { size = it }, label = { it }) { FocusedText("Pick a size") }
            }
        }
        valueNode().assertTextEquals("Medium").performClick()
        onNodeWithText("Large").performClick()
        runOnIdle { assertEquals("Large", size) }
        onNodeWithText("Pick a size").assertIsDisplayed()
        onNodeWithText("Close").performClick()
        waitForIdle()
        onNodeWithText("Pick a size").assertDoesNotExist()
        valueNode().assertTextEquals("Large")
    }

    @Test
    fun editButtonOpensASheetThatClosesOnPickWhenAsked() = runComposeUiTest {
        var size by mutableStateOf<String?>(null)
        setContent {
            TestTheme {
                TabotaboComboBox(
                    options = Sizes,
                    selected = size,
                    onSelect = { size = it },
                    label = { it },
                    placeholder = "Not set",
                    dismissOnOptionSelection = true,
                ) { FocusedText("Pick a size") }
            }
        }
        valueNode().assertTextEquals("Not set")
        onNodeWithContentDescription("Edit").performClick()
        onNodeWithText("Pick a size").assertIsDisplayed()
        onNodeWithText("Close").assertDoesNotExist()
        onNodeWithText("Small").performClick()
        waitForIdle()
        onNodeWithText("Pick a size").assertDoesNotExist()
        valueNode().assertTextEquals("Small")
    }

    @Test
    fun severalValuesAreListedInOptionOrder() = runComposeUiTest {
        var sizes by mutableStateOf(setOf("Large"))
        setContent {
            TestTheme {
                TabotaboComboBox(options = Sizes, selected = sizes, onSelectionChange = { sizes = it }, label = { it }) { FocusedText("Pick sizes") }
            }
        }
        valueNode().performClick()
        onNodeWithText("Small").performClick()
        runOnIdle { assertEquals(setOf("Small", "Large"), sizes) }
        onNodeWithText("Close").performClick()
        waitForIdle()
        valueNode().assertTextEquals("Small, Large")
    }

    @Test
    fun valueAndEditButtonAreEquallyTall() = runComposeUiTest {
        setContent {
            TestTheme {
                TabotaboComboBox(options = Sizes, selected = "Small", onSelect = {}, label = { it }) { FocusedText("Pick a size") }
            }
        }
        val value = valueNode().getUnclippedBoundsInRoot()
        val edit = onNodeWithContentDescription("Edit").getUnclippedBoundsInRoot()
        assertEquals(value.height.value, edit.height.value, 0.5f)
    }

    @Test
    fun valueIsMediumWeight() = runComposeUiTest {
        setContent {
            TestTheme {
                TabotaboComboBox(options = Sizes, selected = "Small", onSelect = {}, label = { it }) { FocusedText("Pick a size") }
            }
        }
        val layouts = mutableListOf<TextLayoutResult>()
        valueNode().performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        assertEquals(FontWeight.Medium, layouts.single().layoutInput.style.fontWeight)
    }

    @Test
    fun disabledComboBoxDoesNotOpen() = runComposeUiTest {
        setContent {
            TestTheme {
                TabotaboComboBox(options = Sizes, selected = "Small", onSelect = {}, label = { it }, enabled = false) { FocusedText("Pick a size") }
            }
        }
        valueNode().assertIsNotEnabled().performClick()
        onNodeWithContentDescription("Edit").assertIsNotEnabled()
        onNodeWithText("Pick a size").assertDoesNotExist()
    }
}
