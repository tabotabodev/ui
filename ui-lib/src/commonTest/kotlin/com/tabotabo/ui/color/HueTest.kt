package com.tabotabo.ui.color

import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class HueTest {

    @Test
    fun hueKeepsAnglesWithinOneTurn() {
        assertEquals(0f, Hue(0f).degrees)
        assertEquals(359.5f, Hue(359.5f).degrees)
    }

    @Test
    fun hueWrapsAnglesBeyondOneTurn() {
        assertEquals(10f, Hue(370f).degrees, 0.001f)
        assertEquals(0f, Hue(720f).degrees, 0.001f)
    }

    @Test
    fun hueWrapsNegativeAngles() {
        assertEquals(350f, Hue(-10f).degrees, 0.001f)
        assertEquals(270f, Hue(-450f).degrees, 0.001f)
    }

    @Test
    fun hueNeverReturnsAFullTurn() {
        assertTrue(Hue(-0.00001f).degrees < 360f)
    }

    @Test
    fun rotateWrapsAroundTheWheel() {
        assertEquals(20f, Hue(350f).rotate(30f).degrees, 0.001f)
        assertEquals(340f, Hue(10f).rotate(-30f).degrees, 0.001f)
    }

    @Test
    fun randomIsDeterministicForASeed() {
        assertEquals(Hue.random(Random(42)), Hue.random(Random(42)))
    }

    @Test
    fun randomStaysWithinOneTurn() {
        val random = Random(7)
        repeat(1_000) {
            val degrees = Hue.random(random).degrees
            assertTrue(degrees >= 0f && degrees < 360f, "out of range: $degrees")
        }
    }

    @Test
    fun toHueReadsTheColorsHue() {
        assertEquals(0f, Color.Red.toHue().degrees, 0.5f)
        assertEquals(120f, Color.Green.toHue().degrees, 0.5f)
        assertEquals(300f, Color.Magenta.toHue().degrees, 0.5f)
        for (degrees in 0 until 360) {
            val hue = Hue(degrees.toFloat())
            assertTrue(Color.hsl(hue.degrees, 0.8f, 0.5f).toHue().distanceTo(hue) < 1f, "hue $degrees")
        }
    }

    @Test
    fun toHueIgnoresAlphaAndColorSpace() {
        val teal = Color(0xFF14808C)
        assertEquals(teal.toHue(), teal.copy(alpha = 0.3f).toHue())
        assertTrue(teal.convert(ColorSpaces.DisplayP3).toHue().distanceTo(teal.toHue()) < 1f)
    }

    @Test
    fun toHueOfAGrayIsZero() {
        for (gray in listOf(Color.Black, Color.Gray, Color.White)) assertEquals(Hue(0f), gray.toHue())
    }

    @Test
    fun distanceToTakesTheShortWayRound() {
        assertEquals(20f, Hue(350f).distanceTo(Hue(10f)), 0.001f)
        assertEquals(180f, Hue(0f).distanceTo(Hue(180f)), 0.001f)
    }
}

class HueStateTest {

    @Test
    fun hueCanBeSetDirectly() {
        val state = HueState(Hue(100f))
        state.hue = Hue(-30f)
        assertEquals(330f, state.hue.degrees, 0.001f)
    }

    @Test
    fun shuffleMovesAwayFromADirectlySetHue() {
        val state = HueState(Hue(0f))
        state.hue = Hue(200f)
        state.shuffle(Random(5), minDistance = 45f)
        assertTrue(state.hue.distanceTo(Hue(200f)) >= 45f - 0.001f)
    }

    @Test
    fun shuffleMovesAtLeastTheMinimumDistance() {
        val state = HueState(Hue(100f))
        val random = Random(1)
        repeat(500) {
            val before = state.hue
            state.shuffle(random, minDistance = 45f)
            assertTrue(before.distanceTo(state.hue) >= 45f - 0.01f, "moved only ${before.distanceTo(state.hue)}")
        }
    }

    @Test
    fun shuffleClampsAnOversizedMinimumToTheOppositeHue() {
        val state = HueState(Hue(30f))
        state.shuffle(Random(3), minDistance = 500f)
        assertEquals(210f, state.hue.degrees, 0.01f)
    }

    @Test
    fun saverRoundTripsTheChoiceAndItsHue() {
        val scope = object : SaverScope {
            override fun canBeSaved(value: Any): Boolean = true
        }
        val choices = listOf(ColorChoice.Random, ColorChoice.Custom(Hue(123.5f)), ColorChoice.Fixed("brand", Hue(27f), "Brand"))
        for (choice in choices) {
            val state = HueState(choice)
            val saved = with(HueState.Saver) { scope.save(state) }
            val restored = HueState.Saver.restore(saved!!)!!
            assertEquals(choice, restored.choice)
            assertEquals(state.hue, restored.hue)
        }
    }

    @Test
    fun startsRandomByDefault() {
        assertEquals(ColorChoice.Random, HueState().choice)
        assertEquals(ColorChoice.Custom(Hue(100f)), HueState(Hue(100f)).choice)
    }

    @Test
    fun settingTheHueIsACustomChoiceAndShufflingARandomOne() {
        val state = HueState()
        state.hue = Hue(40f)
        assertEquals(ColorChoice.Custom(Hue(40f)), state.choice)
        state.shuffle(Random(2))
        assertEquals(ColorChoice.Random, state.choice)
        assertTrue(state.hue.distanceTo(Hue(40f)) >= 45f - 0.001f)
    }

    @Test
    fun selectAppliesAChoice() {
        val brand = ColorChoice.Fixed("brand", Hue(27f))
        val state = HueState()
        state.select(brand)
        assertEquals(brand, state.choice)
        assertEquals(Hue(27f), state.hue)

        state.select(ColorChoice.Random)
        val random = state.hue
        assertNotEquals(Hue(27f), random)
        state.select(ColorChoice.Random)
        assertEquals(random, state.hue, "already random, so the color stays")
    }
}
