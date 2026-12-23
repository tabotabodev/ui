package com.tabotabo.ui.surface

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.tabotabo.ui.TestTheme
import com.tabotabo.ui.button.PrimaryButton
import com.tabotabo.ui.button.SecondaryButton
import com.tabotabo.ui.motion.TabotaboMotion
import kotlin.test.Test
import kotlin.test.assertEquals

private val Cities = listOf("Lisbon", "Porto", "Faro")

@OptIn(ExperimentalTestApi::class)
class BottomSheetsTest {

    @Test
    fun messageButtonDismissesOnce() = assertMessageButtonDismissesOnce(TabotaboMotion.Default)

    @Test
    fun messageButtonDismissesOnceWithReducedMotion() = assertMessageButtonDismissesOnce(TabotaboMotion.Reduced)

    /** Shows a message sheet under [motion], taps its button and expects one dismissal. */
    private fun assertMessageButtonDismissesOnce(motion: TabotaboMotion) = runComposeUiTest {
        var open by mutableStateOf(true)
        var dismissals = 0
        setContent {
            TestTheme(motion = motion) {
                if (open) {
                    TabotaboBottomSheetMessage(
                        onDismissRequest = {
                            dismissals++
                            open = false
                        },
                        description = "Your list is up to date.",
                    ) {
                        UnfocusedText("Changes")
                        FocusedText("saved")
                    }
                }
            }
        }
        onNodeWithText("Changes saved").assertIsDisplayed()
        onNodeWithText("Your list is up to date.").assertIsDisplayed()
        onNodeWithText("OK").performClick()
        waitForIdle()
        onNodeWithText("Changes saved").assertDoesNotExist()
        assertEquals(1, dismissals)
    }

    @Test
    fun alertButtonsRunTheirActionThenDismiss() = runComposeUiTest {
        val events = mutableListOf<String>()
        var open by mutableStateOf(true)
        setContent {
            TestTheme {
                if (open) {
                    TabotaboBottomSheetAlert(
                        onDismissRequest = {
                            events += "dismiss"
                            open = false
                        },
                        description = "This can't be undone.",
                        title = {
                            UnfocusedText("Delete this")
                            FocusedText("trip?")
                        },
                    ) { dismiss ->
                        PrimaryButton("Delete", onClick = {
                            events += "delete"
                            dismiss()
                        })
                        SecondaryButton("Keep it", onClick = dismiss)
                    }
                }
            }
        }
        onNodeWithText("Delete this trip?").assertIsDisplayed()
        onNodeWithText("Keep it").assertIsDisplayed()
        onNodeWithText("Delete").performClick()
        waitForIdle()
        assertEquals(listOf("delete", "dismiss"), events)
    }

    /** The dismissal sees state changed by the pick, even though the slide started before recomposition. */
    @Test
    fun singleSelectorReportsThePickThenDismisses() = runComposeUiTest {
        var open by mutableStateOf(true)
        var city by mutableStateOf<String?>("Lisbon")
        var cityAtDismissal: String? = null
        setContent {
            val current = city
            TestTheme {
                if (open) {
                    TabotaboBottomSheetSingleOptionSelector(
                        onDismissRequest = {
                            cityAtDismissal = current
                            open = false
                        },
                        options = Cities,
                        selected = current,
                        onSelect = { city = it },
                        label = { it },
                    ) { FocusedText("City") }
                }
            }
        }
        onNodeWithText("Lisbon").assertIsSelected()
        onNodeWithText("Porto").performClick()
        waitForIdle()
        onNodeWithText("City").assertDoesNotExist()
        assertEquals("Porto", cityAtDismissal)
    }

    @Test
    fun singleSelectorCanStayOpen() = runComposeUiTest {
        var city by mutableStateOf<String?>(null)
        setContent {
            TestTheme {
                TabotaboBottomSheetSingleOptionSelector(
                    onDismissRequest = {},
                    options = Cities,
                    selected = city,
                    onSelect = { city = it },
                    label = { it },
                    dismissOnOptionSelection = false,
                ) { FocusedText("City") }
            }
        }
        onNodeWithText("Porto").performClick()
        waitForIdle()
        onNodeWithText("Porto").assertIsDisplayed().assertIsSelected()
    }

    @Test
    fun closeButtonIsOptionalAndDismisses() = runComposeUiTest {
        var closeText by mutableStateOf<String?>(null)
        var dismissals = 0
        setContent {
            TestTheme {
                TabotaboBottomSheetMultipleOptionSelector(
                    onDismissRequest = { dismissals++ },
                    options = List(30) { "City $it" },
                    selected = emptySet(),
                    onSelectionChange = {},
                    label = { it },
                    closeText = closeText,
                ) { FocusedText("Cities") }
            }
        }
        onNodeWithText("Close").assertDoesNotExist()
        closeText = "Close"
        // Pinned, so it shows without scrolling past thirty options.
        onNodeWithText("Close").assertIsDisplayed().performClick()
        runOnIdle { assertEquals(1, dismissals) }
    }

    @Test
    fun multipleSelectorTogglesOptionsAndStaysOpen() = runComposeUiTest {
        var cities by mutableStateOf(setOf("Lisbon"))
        setContent {
            TestTheme {
                TabotaboBottomSheetMultipleOptionSelector(
                    onDismissRequest = {},
                    options = Cities,
                    selected = cities,
                    onSelectionChange = { cities = it },
                    label = { it },
                ) { FocusedText("Cities") }
            }
        }
        onNodeWithText("Porto").assertIsOff().performClick().assertIsOn()
        onNodeWithText("Lisbon").assertIsOn().performClick().assertIsOff()
        runOnIdle { assertEquals(setOf("Porto"), cities) }
    }
}
