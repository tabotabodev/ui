package com.tabotabo.ui.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.tabotabo.ui.TestTheme
import com.tabotabo.ui.color.Hue
import com.tabotabo.ui.color.HueState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@OptIn(ExperimentalTestApi::class)
class AppearanceSettingTest {

    @Test
    fun picksAnAppearanceAndShufflesOnTheSameLine() = runComposeUiTest {
        val hueState = HueState(Hue(200f))
        var appearance by mutableStateOf("System")
        setContent {
            TestTheme(hueState = hueState) {
                AppearanceSetting(
                    options = listOf("Light", "Dark", "System"),
                    selected = appearance,
                    onSelect = { appearance = it },
                    label = { it },
                    title = "Appearance",
                    description = "Pick one.",
                    hueState = hueState,
                )
            }
        }
        val edit = onNodeWithContentDescription("Edit").getUnclippedBoundsInRoot()
        val shuffle = onNodeWithContentDescription("Shuffle colors").getUnclippedBoundsInRoot()
        assertEquals(edit.top.value, shuffle.top.value, 0.5f)
        assertEquals(edit.bottom.value, shuffle.bottom.value, 0.5f)

        onNodeWithContentDescription("Shuffle colors").performClick()
        runOnIdle { assertNotEquals(Hue(200f), hueState.hue) }
        onNodeWithContentDescription("Edit").performClick()
        onNodeWithText("Dark").performClick()
        runOnIdle { assertEquals("Dark", appearance) }
    }

    @Test
    fun leavesTheShuffleButtonOutWithoutAHueState() = runComposeUiTest {
        setContent {
            TestTheme {
                AppearanceSetting(listOf("Light", "Dark"), "Dark", onSelect = {}, label = { it }, title = "Appearance", description = "Pick one.")
            }
        }
        onNodeWithContentDescription("Shuffle colors").assertDoesNotExist()
    }
}
