package com.tabotabo.ui.settings

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.runComposeUiTest
import com.tabotabo.ui.TestTheme
import com.tabotabo.ui.color.ColorChoice
import com.tabotabo.ui.color.Hue
import com.tabotabo.ui.color.HueState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

private val Brand = ColorChoice.Fixed("brand", Hue(27f), "Brand")

@OptIn(ExperimentalTestApi::class)
class ColorSettingTest {

    /** Shows a [ColorSetting] with a [Brand] option and returns the choices it reports, as they come in. */
    private fun ComposeUiTest.reportedChoices(hueState: HueState): List<ColorChoice> {
        val reported = mutableListOf<ColorChoice>()
        setContent {
            TestTheme(hueState = hueState) {
                ColorSetting(hueState = hueState, options = listOf(Brand), onChoiceChange = { reported += it })
            }
        }
        return reported
    }

    @Test
    fun sliderSwitchesToMyChoiceAndShuffleBackToRandom() = runComposeUiTest {
        val hueState = HueState()
        val reported = reportedChoices(hueState)
        onNodeWithText("Random").assertExists()

        onNodeWithContentDescription("Hue").performSemanticsAction(SemanticsActions.SetProgress) { it(120f) }
        onNodeWithText("My choice").assertExists()
        runOnIdle { assertEquals(120f, hueState.hue.degrees, 0.5f) }

        onNodeWithContentDescription("Shuffle colors").performClick()
        onNodeWithText("Random").assertExists()
        runOnIdle { assertEquals(listOf(ColorChoice.Custom(Hue(120f)), ColorChoice.Random), reported) }
    }

    /** The thumb has to move when the hue changes without the slider being touched, e.g. by a shuffle. */
    @Test
    fun sliderFollowsAHueSetElsewhere() = runComposeUiTest {
        val hueState = HueState(ColorChoice.Custom(Hue(40f)))
        reportedChoices(hueState)
        runOnIdle { hueState.hue = Hue(200f) }
        waitForIdle()
        val progress = onNodeWithContentDescription("Hue").fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(200f, progress.current, 0.5f)
    }

    @Test
    fun appOptionsApplyTheirOwnColor() = runComposeUiTest {
        val hueState = HueState()
        val reported = reportedChoices(hueState)
        onNodeWithContentDescription("Edit color").performClick()
        onNodeWithText("Brand").performClick()
        runOnIdle {
            assertEquals(Brand.hue, hueState.hue)
            assertEquals<List<ColorChoice>>(listOf(Brand), reported)
        }
    }

    @Test
    fun pickingMyChoiceKeepsTheCurrentRandomColor() = runComposeUiTest {
        val hueState = HueState()
        val hue = hueState.hue
        val reported = reportedChoices(hueState)
        onNodeWithContentDescription("Edit color").performClick()
        onNodeWithText("My choice").performClick()
        runOnIdle { assertEquals<List<ColorChoice>>(listOf(ColorChoice.Custom(hue)), reported) }
    }

    @Test
    fun aRestoredOptionIsSelectedEvenIfItsColorChanged() = runComposeUiTest {
        reportedChoices(HueState(Brand.copy(hue = Hue(200f))))
        onNodeWithContentDescription("Edit color").performClick()
        onNode(hasText("Brand") and isSelectable()).assertIsSelected()
    }

    @Test
    fun shuffleButtonSitsBesideTheChoice() = runComposeUiTest {
        reportedChoices(HueState())
        val choice = onNode(hasText("Random") and hasClickAction()).getUnclippedBoundsInRoot()
        val shuffle = onNodeWithContentDescription("Shuffle colors").getUnclippedBoundsInRoot()
        assertEquals(choice.top.value, shuffle.top.value, 0.5f)
        assertEquals(choice.bottom.value, shuffle.bottom.value, 0.5f)
        assertNotEquals(choice.left, shuffle.left)
    }
}
