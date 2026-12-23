package com.tabotabo.ui.surface

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.tabotabo.ui.TestTheme
import com.tabotabo.ui.color.TabotaboColors
import com.tabotabo.ui.theme.TabotaboTheme
import kotlin.test.Test
import kotlin.test.assertEquals

/** Tag of the background box around the card under test. */
private const val CANVAS = "canvas"

/** Space between the edge of the canvas and the card. */
private val CardInset = 40.dp

@OptIn(ExperimentalTestApi::class)
class TabotaboCardTest {

    /** Highlighting only recolors the outline: the pixels around the card stay plain background. */
    @Test
    fun highlightTurnsTheOutlinePrimaryAndDrawsNothingAroundTheCard() = runComposeUiTest {
        var highlighted by mutableStateOf(false)
        var inset = 0
        lateinit var colors: TabotaboColors
        setContent {
            TestTheme {
                colors = TabotaboTheme.colors
                inset = with(LocalDensity.current) { CardInset.roundToPx() }
                Box(Modifier.testTag(CANVAS).size(200.dp).background(colors.background).padding(CardInset)) {
                    TabotaboCard(Modifier.fillMaxSize(), highlighted = highlighted) {}
                }
            }
        }

        /** The canvas as currently drawn. */
        fun pixels(): PixelMap = onNodeWithTag(CANVAS).captureToImage().toPixelMap()

        with(pixels()) {
            assertEquals(colors.outline, this[inset, height / 2])
            assertEquals(colors.surface, this[width / 2, height / 2])
        }

        highlighted = true
        waitForIdle()
        with(pixels()) {
            assertEquals(colors.primary, this[inset, height / 2])
            assertEquals(colors.surface, this[width / 2, height / 2])
            for (x in 0 until inset) assertEquals(colors.background, this[x, height / 2], "left of the card at x=$x")
            for (y in height - inset until height) assertEquals(colors.background, this[width / 2, y], "below the card at y=$y")
        }
    }
}
