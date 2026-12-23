package com.tabotabo.ui.layout

import androidx.compose.ui.unit.dp
import com.tabotabo.ui.button.TabotaboButtonDefaults
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DimensionScaleTest {

    /** Recomputes both number families from their definitions and compares them with the scale. */
    @Test
    fun containsExactlyThePowersOfTwoAndAntiPrimes() {
        var mostDivisors = 0
        for (number in 1..4096) {
            val divisors = (1..number).count { number % it == 0 }
            val isAntiPrime = divisors > mostDivisors
            mostDivisors = maxOf(mostDivisors, divisors)
            val isPowerOfTwo = number and (number - 1) == 0
            assertEquals(isPowerOfTwo || isAntiPrime, number.dp in DimensionScale, "$number")
        }
    }

    @Test
    fun fractionsAreOffTheScale() {
        assertTrue(1.5.dp !in DimensionScale)
        assertTrue(0.dp in DimensionScale)
    }

    @Test
    fun nearestPicksTheClosestSizeAndPrefersPowersOfTwoOnATie() {
        assertEquals(32.dp, DimensionScale.nearest(31.2.dp))
        assertEquals(60.dp, DimensionScale.nearest(56.dp))
        assertEquals(16.dp, DimensionScale.nearest(20.dp)) // as close to 24
        assertEquals(8.dp, DimensionScale.nearest(10.dp)) // as close to 12
    }

    @Test
    fun everyTokenIsOnTheScale() {
        val tokens = SizeClass.entries.map { TabotaboDimensions.default(it) }.flatMap {
            listOf(it.buttonCorner, it.cardCorner, it.outlineWidth, it.highlightOutlineWidth) +
                with(it.spacing) { listOf(xs, s, m, l, xl) }
        } + with(TabotaboButtonDefaults) { listOf(BorderWidth, MinHeight, IconSize, IconSpacing) }
        for (token in tokens) assertTrue(token in DimensionScale, "$token")
    }
}
