package com.tabotabo.ui.surface

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.tabotabo.ui.TestTheme
import com.tabotabo.ui.color.TabotaboColors
import com.tabotabo.ui.theme.TabotaboTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class OptionItemTest {

    @Test
    fun radioOptionReportsSelectionAndClicks() = runComposeUiTest {
        var selected by mutableStateOf(false)
        setContent {
            TestTheme { TabotaboOptionItem("Lisbon", selected = selected, onClick = { selected = true }) }
        }
        onNodeWithText("Lisbon").assertIsNotSelected().performClick().assertIsSelected()
    }

    @Test
    fun checkboxOptionReportsItsToggleState() = runComposeUiTest {
        var selected by mutableStateOf(false)
        setContent {
            TestTheme {
                TabotaboOptionItem("Lisbon", selected = selected, onClick = { selected = !selected }, role = Role.Checkbox)
            }
        }
        onNodeWithText("Lisbon").assertIsOff().performClick().assertIsOn().performClick().assertIsOff()
    }

    @Test
    fun disabledOptionIgnoresClicks() = runComposeUiTest {
        var clicks = 0
        setContent {
            TestTheme { TabotaboOptionItem("Lisbon", selected = false, onClick = { clicks++ }, enabled = false) }
        }
        onNodeWithText("Lisbon").performClick()
        runOnIdle { assertEquals(0, clicks) }
    }

    /** The tick's area on the right stays plain surface until the option is selected. */
    @Test
    fun tickShowsOnlyWhileSelected() = runComposeUiTest {
        var selected by mutableStateOf(false)
        var tickInset = 0
        lateinit var colors: TabotaboColors
        setContent {
            TestTheme {
                colors = TabotaboTheme.colors
                // Horizontal content padding plus half the icon: the middle of the tick.
                tickInset = with(LocalDensity.current) { 24.dp.roundToPx() }
                TabotaboOptionItem("Lisbon", selected = selected, onClick = {}, modifier = Modifier.width(300.dp))
            }
        }

        /** The colors down the middle of the tick's area, without the outline at either end. */
        fun tickColumn(): List<Color> {
            val pixels = onNodeWithText("Lisbon").captureToImage().toPixelMap()
            return (pixels.height / 4 until pixels.height * 3 / 4).map { pixels[pixels.width - tickInset, it] }
        }

        assertTrue(tickColumn().all { it == colors.surface })
        selected = true
        waitForIdle()
        assertTrue(colors.primary in tickColumn())
    }
}
