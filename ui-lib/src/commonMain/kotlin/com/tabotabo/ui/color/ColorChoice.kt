package com.tabotabo.ui.color

import androidx.compose.runtime.Immutable

/**
 * What decides the app's color. [HueState.choice] holds the current one.
 *
 * **The library never saves it.** It tells the app what was chosen and accepts a choice back through
 * [rememberHueState] or [HueState.select]; keeping it between launches is up to the app. To save one:
 * [Random] needs only a marker (or nothing, as it is the default), [Custom] its `hue.degrees`, and
 * [Fixed] its `id`.
 */
@Immutable
public sealed interface ColorChoice {

    /** The hue this choice stands for, or null for [Random], where [HueState] picks one. */
    public val hue: Hue?

    /** A new random hue on every launch and every shuffle. The default. */
    public data object Random : ColorChoice {
        override val hue: Hue? get() = null
    }

    /** "My choice": the [hue] the user set, e.g. with the slider. */
    public data class Custom(override val hue: Hue) : ColorChoice

    /**
     * An option the app adds, with a color of its own, e.g. its brand or Material You's.
     *
     * @property id Identifies the option, also when its [hue] or [label] changes. Save this.
     * @property label Display text.
     */
    public data class Fixed(val id: String, override val hue: Hue, val label: String = id) : ColorChoice
}
