package com.tabotabo.ui.color

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import kotlin.jvm.JvmInline
import kotlin.random.Random

/** Number of degrees in a full turn of the color wheel. */
private const val FULL_TURN = 360f

/**
 * A hue angle in degrees, always normalised to `[0, 360)`. Create one with `Hue(degrees)`, which
 * wraps any angle (negative or beyond a full turn).
 */
@JvmInline
public value class Hue private constructor(public val degrees: Float) {

    /** Returns this hue rotated by [degrees] and wrapped into `[0, 360)`. */
    public fun rotate(degrees: Float): Hue = Companion(this.degrees + degrees)

    public companion object {
        /** Creates a [Hue] from any angle in [degrees], wrapping it into `[0, 360)`. */
        public operator fun invoke(degrees: Float): Hue {
            val wrapped = degrees % FULL_TURN
            val normalised = if (wrapped < 0f) wrapped + FULL_TURN else wrapped
            // `-0.0001 % 360 + 360` can round to exactly 360 in Float; fold it back to 0.
            return Hue(if (normalised >= FULL_TURN) 0f else normalised)
        }

        /** Returns a uniformly random hue. [random] is injectable for deterministic tests. */
        public fun random(random: Random = Random.Default): Hue = invoke(random.nextFloat() * FULL_TURN)
    }
}

/**
 * Returns the hue of this color, e.g. to build a theme from a brand color. Its saturation, lightness
 * and alpha are dropped, so the theme's primary shares the hue but is rarely the exact same color.
 * Black, white and grays have no hue and return `Hue(0f)`, which is red.
 */
public fun Color.toHue(): Hue = Hue(convert(ColorSpaces.Srgb).toHsl().hue)

/** Shortest angular distance between two hues, in `[0, 180]`. */
internal fun Hue.distanceTo(other: Hue): Float {
    val difference = kotlin.math.abs(degrees - other.degrees)
    return minOf(difference, FULL_TURN - difference)
}

/**
 * Holds the app's color for the session: the user's [choice] and the [hue] it stands for. Reading
 * either in composition subscribes to changes. It is never saved between launches; see [ColorChoice].
 */
@Stable
public class HueState private constructor(initial: ColorChoice, randomHue: Hue) {

    /** Starts from [initial], e.g. the choice the app saved. [ColorChoice.Random] gets a new random hue. */
    public constructor(initial: ColorChoice = ColorChoice.Random) : this(initial, Hue.random())

    /** Starts from an explicit [initial] hue, as [ColorChoice.Custom]. */
    public constructor(initial: Hue) : this(ColorChoice.Custom(initial))

    /** The hue in use while [choice] is [ColorChoice.Random]. */
    private var randomHue: Hue by mutableStateOf(randomHue)

    /** What decides the [hue]. Change it with [select], [shuffle] or by setting [hue]. */
    public var choice: ColorChoice by mutableStateOf(initial)
        private set

    /**
     * The current hue. Setting it recolors everything themed from this state and turns [choice] into
     * [ColorChoice.Custom]; any angle is accepted, since [Hue] is already normalised to `[0, 360)`.
     */
    public var hue: Hue
        get() = choice.hue ?: randomHue
        set(value) {
            choice = ColorChoice.Custom(value)
        }

    /**
     * Applies [choice], e.g. one the app loaded after start-up. Going to [ColorChoice.Random] shuffles;
     * when it is already random, the current hue stays.
     */
    public fun select(choice: ColorChoice) {
        when {
            choice != ColorChoice.Random -> this.choice = choice
            this.choice != ColorChoice.Random -> shuffle()
        }
    }

    /**
     * Replaces [hue] with a random hue at least [minDistance] degrees away from the current one, so a
     * shuffle always looks like a change, and turns [choice] into [ColorChoice.Random].
     * [minDistance] is clamped to `[0, 180]`.
     */
    public fun shuffle(random: Random = Random.Default, minDistance: Float = 45f) {
        val distance = minDistance.coerceIn(0f, FULL_TURN / 2)
        val offset = distance + random.nextFloat() * (FULL_TURN - 2 * distance)
        randomHue = hue.rotate(offset)
        choice = ColorChoice.Random
    }

    public companion object {
        private const val RANDOM = "random"
        private const val CUSTOM = "custom"
        private const val FIXED = "fixed"

        /**
         * Keeps the choice and the hue across configuration changes, for `rememberSaveable`. The format
         * is internal: to keep a choice between launches, save it as [ColorChoice] describes.
         */
        public val Saver: Saver<HueState, Any> = listSaver(
            save = { state ->
                when (val choice = state.choice) {
                    ColorChoice.Random -> listOf(state.hue.degrees, RANDOM)
                    is ColorChoice.Custom -> listOf(state.hue.degrees, CUSTOM)
                    is ColorChoice.Fixed -> listOf(state.hue.degrees, FIXED, choice.id, choice.label)
                }
            },
            restore = { saved ->
                val hue = Hue(saved[0] as Float)
                when (saved[1]) {
                    FIXED -> HueState(ColorChoice.Fixed(id = saved[2] as String, hue = hue, label = saved[3] as String))
                    CUSTOM -> HueState(hue)
                    else -> HueState(ColorChoice.Random, hue)
                }
            },
        )
    }
}

/**
 * Remembers a [HueState] for the session. It survives recomposition and configuration changes, and
 * starts again from [initial] on every cold launch / page load.
 *
 * **The library doesn't save the user's color.** An app that offers the choice (see `ColorSetting`)
 * saves it itself and passes it back here. If it loads later, call [HueState.select] with it.
 *
 * @param initial The saved choice, or [ColorChoice.Random] for a new random hue on every launch.
 *   Read once; use [HueState.select] to change it afterwards.
 */
@Composable
public fun rememberHueState(initial: ColorChoice = ColorChoice.Random): HueState =
    rememberSaveable(saver = HueState.Saver) { HueState(initial) }

/**
 * Remembers a [HueState] that starts from an explicit hue, as [ColorChoice.Custom].
 *
 * @param initial Produces the first hue; called only when no saved state exists.
 */
@Composable
public fun rememberHueState(initial: () -> Hue): HueState =
    rememberSaveable(saver = HueState.Saver) { HueState(initial()) }
