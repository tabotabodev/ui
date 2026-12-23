package com.tabotabo.ui.layout

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/** Powers of two: the preferred sizes. */
private val PowersOfTwo = listOf(1, 2, 4, 8, 16, 32, 64, 128, 256, 512, 1024, 2048, 4096)

/** Anti-primes (highly composite numbers): each has more divisors than any smaller number. */
private val AntiPrimes = listOf(1, 2, 4, 6, 12, 24, 36, 48, 60, 120, 180, 240, 360, 720, 840, 1260, 1680, 2520)

/**
 * The sizes the design system uses, up to 4096dp: a power of two where one fits, otherwise an
 * anti-prime (a number with more divisors than any smaller one, such as 12, 24 or 360). Zero is
 * always allowed.
 *
 * Every token is on the scale. Use it for your own sizes too, e.g. `DimensionScale.nearest(width * 0.1f)`.
 * Font sizes and the 600dp tablet breakpoint of [SizeClass] are exempt.
 */
public object DimensionScale {
    /** Powers of two come before anti-primes, so [nearest] prefers them when two sizes are equally close. */
    private val sizes = (listOf(0) + PowersOfTwo + AntiPrimes).map { it.dp }

    /** Whether [size] is on the scale. */
    public operator fun contains(size: Dp): Boolean = size in sizes

    /** The size on the scale closest to [size]; a power of two when two are equally close. */
    public fun nearest(size: Dp): Dp = sizes.minBy { abs(it.value - size.value) }
}
