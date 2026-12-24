package com.tabotabo.ui.surface

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import com.tabotabo.ui.TestTheme
import com.tabotabo.ui.color.TabotaboColors
import com.tabotabo.ui.theme.TabotaboTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Tag of the whole control: the value and the power button. */
private const val SWITCH = "switch"

/** The part of the switch that shows the text, and the only one accessibility services see. */
@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.valueNode() = onNode(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch))

/** Taps the middle of the power button: a circle as tall as the control, at its right end. */
@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.tapPowerButton() {
    onNodeWithTag(SWITCH).performTouchInput { click(Offset(width - height / 2f, height / 2f)) }
}

/** Every color in the power button's square, as currently drawn. */
@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.powerButtonColors(): Set<Color> {
    val pixels = onNodeWithTag(SWITCH).captureToImage().toPixelMap()
    return buildSet {
        for (x in pixels.width - pixels.height until pixels.width) for (y in 0 until pixels.height) add(pixels[x, y])
    }
}

@OptIn(ExperimentalTestApi::class)
class SwitchTest {

    @Test
    fun tappingTheTextTogglesAndSwapsIt() = runComposeUiTest {
        var checked by mutableStateOf(false)
        setContent {
            TestTheme {
                TabotaboSwitch(checked = checked, onCheckedChange = { checked = it }, trueText = "Sounds on", falseText = "Sounds off")
            }
        }
        valueNode().assertTextEquals("Sounds off").assertIsOff().performClick()
        runOnIdle { assertTrue(checked) }
        valueNode().assertTextEquals("Sounds on").assertIsOn().performClick()
        runOnIdle { assertFalse(checked) }
        valueNode().assertTextEquals("Sounds off").assertIsOff()
    }

    @Test
    fun tappingThePowerButtonToggles() = runComposeUiTest {
        var checked by mutableStateOf(false)
        setContent {
            TestTheme { TabotaboSwitch(checked = checked, onCheckedChange = { checked = it }, modifier = Modifier.testTag(SWITCH)) }
        }
        tapPowerButton()
        runOnIdle { assertTrue(checked) }
        valueNode().assertTextEquals("On")
        tapPowerButton()
        runOnIdle { assertFalse(checked) }
        valueNode().assertTextEquals("Off")
    }

    @Test
    fun disabledSwitchIgnoresTaps() = runComposeUiTest {
        var changes = 0
        setContent {
            TestTheme {
                TabotaboSwitch(checked = true, onCheckedChange = { changes++ }, modifier = Modifier.testTag(SWITCH), enabled = false)
            }
        }
        valueNode().assertIsNotEnabled().assertIsOn().performClick()
        tapPowerButton()
        runOnIdle { assertEquals(0, changes) }
    }

    @Test
    fun powerButtonIsPrimaryOnlyWhileCheckedAndEnabled() = runComposeUiTest {
        var checked by mutableStateOf(false)
        var enabled by mutableStateOf(true)
        lateinit var colors: TabotaboColors
        setContent {
            TestTheme {
                colors = TabotaboTheme.colors
                TabotaboSwitch(checked = checked, onCheckedChange = {}, modifier = Modifier.testTag(SWITCH), enabled = enabled)
            }
        }
        with(powerButtonColors()) {
            assertTrue(colors.accent in this)
            assertFalse(colors.primary in this)
        }

        checked = true
        waitForIdle()
        with(powerButtonColors()) {
            assertTrue(colors.primary in this)
            assertFalse(colors.accent in this)
        }

        enabled = false
        waitForIdle()
        assertFalse(colors.primary in powerButtonColors())
    }

    @Test
    fun contentDescriptionNamesTheSwitch() = runComposeUiTest {
        setContent {
            TestTheme { TabotaboSwitch(checked = true, onCheckedChange = {}, contentDescription = "Sounds") }
        }
        valueNode().assertContentDescriptionEquals("Sounds").assertIsOn()
    }
}
