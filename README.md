<img src="branding/icon.png" alt="Tabotabo UI mascot" width="96" align="right">

# Tabotabo UI

A Compose Multiplatform design system: one random hue per session, Montserrat type with bold-in-primary key phrases, outlined cards, and typewriter headlines.

**[Website](https://tabotabodev.github.io/ui/)** · **[Live showcase](https://tabotabodev.github.io/ui/showcase/)** · **[API reference](https://tabotabodev.github.io/ui/api/)** (always the latest `main`)

Targets **Android, iOS, Desktop (JVM), JS and Wasm**. It works in plain Android (Jetpack Compose) apps too.

The library is platform-free. It never reads OS settings or touches platform classes like `Context`. Your app owns the appearance choice (Light / Dark / System), persists it, and tints system bars through a small hook.

---

## Install

**Coordinates:** `io.github.tabotabodev:tabotabo-ui`. Releases are listed on [Maven Central](https://central.sonatype.com/artifact/io.github.tabotabodev/tabotabo-ui).

Make sure `mavenCentral()` is in your repositories (`settings.gradle.kts`):

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}
```

### Kotlin Multiplatform

```kotlin
// build.gradle.kts of your shared module
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("io.github.tabotabodev:tabotabo-ui:0.3.1")
        }
    }
}
```

### Android only

```kotlin
// app/build.gradle.kts
dependencies {
    implementation("io.github.tabotabodev:tabotabo-ui:0.3.1")
}
```

Gradle picks the Android variant automatically.

### Version catalog

```toml
[libraries]
tabotabo-ui = { module = "io.github.tabotabodev:tabotabo-ui", version = "0.3.1" }
```

### Requirements

| | Minimum |
|---|---|
| Android `minSdk` | 29 |
| Android `compileSdk` | 37.1 |
| Kotlin | 2.5 |
| Compose Multiplatform | 1.13 |

The library exposes Compose `runtime`, `foundation`, `ui` and `material3` as `api` dependencies, so you don't need to add them yourself.

---

## Quick start

Wrap your UI in `TabotaboTheme`. Resolve the user's appearance choice into `darkTheme` yourself:

```kotlin
enum class AppearanceChoice { Light, Dark, System }

@Composable
fun App() {
    var appearance by rememberSaveable { mutableStateOf(AppearanceChoice.System) } // persist it your way
    val hueState = rememberHueState() // a random hue on every launch; pass a saved ColorChoice to keep the user's

    TabotaboTheme(
        darkTheme = when (appearance) {
            AppearanceChoice.Light -> false
            AppearanceChoice.Dark -> true
            AppearanceChoice.System -> isSystemInDarkTheme()
        },
        hueState = hueState,
        systemBars = null, // see "Platform hooks"
    ) {
        HomeScreen()
    }
}
```

If your app has its own color, pass a `hue` instead of a `hueState`:

```kotlin
TabotaboTheme(hue = Hue(210f), darkTheme = dark) { HomeScreen() }
TabotaboTheme(hue = brandColor.toHue(), darkTheme = dark) { HomeScreen() }
```

Only the hue is used. Saturation and lightness stay the library's own, so text is readable at any hue, and `primary` is rarely the exact brand color.

`TabotaboTheme` also installs a restyled `MaterialTheme`, so stock Material3 components follow the scheme.

```kotlin
TabotaboTheme.colors      // TabotaboColors
TabotaboTheme.typography  // Material Typography
TabotaboTheme.dimensions  // spacing, corners, strokes, margins
TabotaboTheme.motion      // animation tokens
```

By default, buttons have 32dp corners (`buttonCorner`), and cards and dialogs have 16dp corners (`cardCorner`). Change either for the whole app with `TabotaboTheme(dimensions = TabotaboDimensions(cardCorner = 12.dp))`.

Every size is on one scale: a power of two where one fits (1, 2, 4, 8, 16, 32, 64, 128, 256, 512, 1024), otherwise an anti-prime (6, 12, 24, 36, 48, 60, 120, 180, 240, 360, 720). `size in DimensionScale` checks a size and `DimensionScale.nearest(size)` rounds one. In this repo, `DimensionRuleTest` fails on any `.dp` literal that is off the scale. Font sizes and the 600dp tablet breakpoint are exempt.

---

## API usage

Packages live under `com.tabotabo.ui`.

### Color: `color`

All roles come from one hue, and every text role is nudged until it meets WCAG 4.5:1 contrast against both the background and the surface. `outline` is a soft, decorative border for cards, dialogs and tags. `outlineStrong` is nudged to 3:1 and borders interactive controls (secondary buttons, unselected pills). `primaryMuted` is a thin wash of primary behind the value of a combo box or switch, and `onPrimaryMuted` is primary nudged to 4.5:1 on it.

```kotlin
val colors = tabotaboColors(Hue(210f), isDark = true)
colors.background; colors.surface; colors.primary; colors.accent; colors.muted
colors.outline; colors.outlineStrong; colors.disabled

colors.distinct(index = 2)          // a distinct, readable color for people / series / tags (golden-angle steps)

hueState.shuffle()                  // "Shuffle colors"
hueState.hue = Hue(120f)            // set a specific hue, e.g. from a slider
hueState.choice                     // what decides the hue: Random, Custom or Fixed
Hue.random()                        // a random hue
Color(0xFF14808C).toHue()           // the hue of a color; grays have none and give Hue(0f), red
Hue(-30f).degrees                   // 330.0: any angle is normalised

// Material3 ColorSchemes, if you only want the colors
// (M3 outline = outlineStrong, outlineVariant = outline; error colors stay Material's own)
tabotaboDarkColorScheme(hue); tabotaboLightColorScheme(hue)
randomDarkColorScheme(); randomLightColorScheme()  // each picks its own hue

// Contrast helpers
contrastRatio(foreground, background)
color.ensureContrast(ContrastTargets.Text, listOf(background, surface))
```

> To switch between light and dark, build both from the **same** `Hue` (`TabotaboTheme` does this). Two separate `random*ColorScheme()` calls give unrelated colors.

### Typography: `typography`

Montserrat is bundled and is the default. To use your own fonts:

```kotlin
TabotaboTheme(
    darkTheme = dark,
    typography = tabotaboTypography(
        displayFamily = myDisplayFont, // hero, headline, screen title
        bodyFamily = myBodyFont,       // body, caption, footnote
        labelFamily = myLabelFont,     // buttons, labels, tags
    ),
) { … }
```

Role accessors on `Typography`: `heroTitle` (42sp Light), `headline` (34sp Light), `screenTitle` (32sp Light), `buttonLabel` (16sp Bold), `body` (14sp), `factTitle` (14sp Medium), `caption` (13sp), `label` (13sp Bold), `footnote` (11sp). Material's `headlineMedium` is Light too.

### Emphasis and typewriter text: `text`

A headline is built from segments and renders as a **single text**, so it wraps naturally. Every hero, headline and title is **Light + Bold**: unfocused words are Light, and focused phrases are Bold and drawn in the primary color.

```kotlin
TypewriterText {              // types in once, letter by letter
    UnfocusedText("Hello")
    FocusedText("User")       // starts after "Hello" finishes
}

EmphasisText {                // the same, without animation
    UnfocusedText("Where to")
    FocusedText("next")
    UnfocusedText("?")        // no space is added before punctuation
}

// Translations: keep the focused phrase separate
TypewriterText { Formatted(stringResource(Res.string.plan_title), "trip") } // "Plan the %s"

// Spacing control
EmphasisText { UnfocusedText("Note"); NoSpace(); FocusedText("book") }
```

Controlling the reveal:

```kotlin
val state = rememberTypewriterState(
    key = statusId,                     // a new key restarts the reveal
    startDelay = 400.milliseconds,      // e.g. chain after a title
    onFinished = { /* … */ },
)
TypewriterText(state = state, minLines = 2) { … } // reserve lines so the layout never shifts
state.skip(); state.restart(); state.isFinished
```

A typed-in text doesn't replay on recomposition or configuration changes. Changing the text types it in again. Typing only redraws the text; it never recomposes or re-measures it.

Ready-made roles: `ScreenTitle { … }`, `HeroTitle { … }` (both Light + Bold), `Subtitle("…")`, `Fact(title = "App version", value = "1.2.0")`.

### Buttons: `button`

Buttons are outlined, with a surface fill. **Primary** uses the primary color for its border and label. **Secondary** has an `outlineStrong` border (3:1 contrast) and an accent label. Disabled buttons use the `disabled` color. Hover, focus and press feedback is Material's ripple.

```kotlin
ActionStack {                                   // full width, stacked, centred
    PrimaryButton("Get started", onClick = ::start)
    SecondaryButton("Settings", onClick = ::openSettings, enabled = canOpen)
}

PrimaryButton(onClick = ::share, leadingIcon = { MyShareIcon() }, text = "Share") // icons are tinted automatically

PrimaryButton(onClick = ::start) {              // slot API
    Text("Custom content")
}

IconAction(onClick = ::back, contentDescription = "Back") { MyArrowIcon() }       // bare icon, 48dp target
TabotaboIconButton(onClick = ::edit, contentDescription = "Edit") { MyEditIcon() } // outlined, as tall as a text button
```

Long labels scroll as a marquee instead of wrapping. Override colors with `TabotaboButtonDefaults.primaryColors().copy(…)`.

### Surfaces: `surface`

```kotlin
TabotaboCard(highlighted = isSelected, onClick = { select() }) {   // outline turns primary when highlighted
    Text("Card content")
}

SelectablePillRow(                                  // selected: primary outline; others: outlineStrong
    options = listOf("Daily", "Weekly", "Monthly"),
    selected = period,
    onSelect = { period = it },
    label = { it },
)

Tag("Beta")                                        // tiny display-only pill
Modifier.outlined(color, 2.dp, shape)              // the card outline, for custom shapes

TabotaboDialog(
    onDismissRequest = { show = false },
    confirmText = "Got it",
    onConfirm = { show = false },
    title = { UnfocusedText("Changes"); FocusedText("saved") },
) { Subtitle("Your list is up to date.") }
```

Bottom sheets work like the dialog: compose one to show it, and remove it in `onDismissRequest`. Swiping, the scrim and back all slide it away first; from inside, call the `dismiss` you're given to do the same.

```kotlin
TabotaboBottomSheetAlert(                           // optional icon, title, description, buttons
    onDismissRequest = { show = false },
    description = "Its places and notes go with it.",
    title = { UnfocusedText("Delete this"); FocusedText("trip?") },
) { dismiss ->
    PrimaryButton("Delete", onClick = { delete(); dismiss() })
    SecondaryButton("Keep it", onClick = dismiss)
}

TabotaboBottomSheetMessage(                         // the same with a single OK button
    onDismissRequest = { show = false },
    description = "Your list is up to date.",
) { UnfocusedText("Changes"); FocusedText("saved") }

TabotaboBottomSheetSingleOptionSelector(            // closes on pick; dismissOnOptionSelection = false keeps it open
    onDismissRequest = { show = false },
    options = cities,
    selected = city,
    onSelect = { city = it },
    label = { it.name },
) { UnfocusedText("Where to"); FocusedText("next?") }

TabotaboBottomSheetMultipleOptionSelector(          // toggles options and stays open; closeText = "Close" adds a button
    onDismissRequest = { show = false },
    options = cities,
    selected = visited,                             // a Set
    onSelectionChange = { visited = it },
    label = { it.name },
) { UnfocusedText("Where have you"); FocusedText("been?") }

TabotaboBottomSheet(onDismissRequest = { show = false }) { dismiss -> /* your own content */ }
TabotaboOptionItem("Lisbon", selected = true, onClick = { })   // the selectors' option, on its own
```

A combo box shows the current value with an edit button beside it, and opens the matching selector sheet to change it. Every pick applies right away.

```kotlin
TabotaboComboBox(                                   // stays open, with a close button
    options = sizes,
    selected = size,
    onSelect = { size = it },
    label = { it.name },
    dismissOnOptionSelection = false,               // true: picking closes the sheet, and there is no close button
) { UnfocusedText("Pick a"); FocusedText("size") }

TabotaboComboBox(                                   // several values: pass a Set
    options = toppings,
    selected = chosen,
    onSelectionChange = { chosen = it },
    label = { it.name },
) { UnfocusedText("Pick your"); FocusedText("toppings") }
```

A switch looks the same, with a power button instead of the edit button and no sheet: tapping either part toggles it. While on, the button's outline and icon turn primary.

```kotlin
TabotaboSwitch(
    checked = sounds,
    onCheckedChange = { sounds = it },
    trueText = "Sounds on",                         // default "On"
    falseText = "Sounds off",                       // default "Off"
)
```

### Layout: `layout`

`ScreenScaffold` handles both orientations from its own constraints:

- **Portrait:** header on top, content centred, actions pinned to the bottom.
- **Landscape:** content scrolls on the left; header and actions sit on the right, vertically centred and scrollable.
- **Web** (`webLayout = true`): one centred column (max 1024dp), with actions capped at 512dp.

```kotlin
ScreenScaffold(
    webLayout = isBrowser,
    header = {
        ScreenHeader(
            onBack = ::back, backContentDescription = "Back",
            subtitle = "Pick a destination and dates.",
        ) { UnfocusedText("Plan the"); FocusedText("trip") }
    },
    actions = { PrimaryButton("Continue", onClick = ::next) },
) {
    CardList(items = destinations, key = { it.id }) { place -> DestinationCard(place) } // scrolling column; a grid on web
}
```

`LocalScreenLayoutInfo.current` exposes `isLandscape`, `sizeClass`, `horizontalMargin` and `isWebLayout` inside the scaffold. For tablet spacing, pass `TabotaboDimensions.default(SizeClass.Expanded)`.

### Motion: `motion`

```kotlin
PopInContent(targetState = count) { Text("$it") }   // fade + scale-in when the value changes
Text("Thinking…", Modifier.pulse(active = isThinking))
Box(Modifier.celebrate(trigger = milestone))          // bouncy scale-up when the trigger changes

TabotaboTheme(darkTheme = dark, motion = TabotaboMotion.Reduced) { … } // honour reduce-motion
```

### Settings: `settings`

```kotlin
AppearanceSetting(
    options = AppearanceChoice.entries,
    selected = appearance,
    onSelect = { appearance = it /* and persist */ },
    label = { it.name },
    title = "Appearance",
    description = "Pick light or dark, or follow your device.",
    hueState = hueState,                            // adds the color controls; leave out for a fixed color
    colorOptions = colorOptions,                    // your own colors, see below
    onColorChoiceChange = { saveColor(it) },        // yours to save, see below
)
SettingsSection(title = "About") { Fact("App version", "1.0.0") }
```

The color controls are a combo box, a shuffle button and a hue slider. The combo box shows what decides the color, a `ColorChoice`:

| Choice | Shown as | Color |
|---|---|---|
| `ColorChoice.Random` (default) | Random | A new hue on every launch. Shuffling switches to it. |
| `ColorChoice.Custom(hue)` | My choice | The hue the user set. Touching the slider switches to it. |
| `ColorChoice.Fixed(id, hue, label)` | Your `label` | An option your app adds in `colorOptions`, such as its brand, or Material You with `dynamicDarkColorScheme(context).primary.toHue()` on Android 12+. |

> **Your app saves the color, not the library.** The library tells you what was chosen and accepts it back, and forgets it when the app closes. If you don't save it, every launch is random again.

```kotlin
// Your own options, if you have any
val colorOptions = listOf(ColorChoice.Fixed("brand", brandColor.toHue(), "Brand"))

// Save it with whatever you use for preferences (`prefs` stands for yours)
fun saveColor(choice: ColorChoice) = when (choice) {
    ColorChoice.Random -> prefs.remove("color")
    is ColorChoice.Custom -> prefs.putString("color", choice.hue.degrees.toString())
    is ColorChoice.Fixed -> prefs.putString("color", choice.id)   // the id, as its hue may change
}

// Read it back, and pass it in at the root
fun savedColor(): ColorChoice {
    val saved = prefs.getString("color") ?: return ColorChoice.Random
    return colorOptions.firstOrNull { it.id == saved }
        ?: saved.toFloatOrNull()?.let { ColorChoice.Custom(Hue(it)) }
        ?: ColorChoice.Random
}

val hueState = rememberHueState(savedColor())       // read once
hueState.select(choice)                             // for a choice that loads later
```

`onColorChoiceChange` is called once per pick, shuffle or finished drag. If other controls change the color too, observe `hueState.choice` instead. `ColorSetting` is the same controls without the appearance, `HueSlider` is just the slider, and `ColorSettingLabels` holds every text.

---

## Platform hooks

The library leaves platform work to you through `SystemBarsAppearance`, which is called whenever the resolved colors change:

```kotlin
// androidMain: light/dark system-bar icons for an edge-to-edge activity
@Composable
fun rememberSystemBarsAppearance(): SystemBarsAppearance {
    val view = LocalView.current
    return remember(view) {
        SystemBarsAppearance { colors ->
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !colors.isDark
                isAppearanceLightNavigationBars = !colors.isDark
            }
        }
    }
}
```

On other platforms, pass `systemBars = null` or set a web `<meta name="theme-color">` from `colors.background`.

---

## Repository layout

| Module | Purpose |
|---|---|
| `ui-lib` (Gradle project `:tabotabo-ui`) | The published library |
| `shared` | Showcase app UI consuming the library |
| `website` | The project website, a Kotlin/Wasm app built with the library |
| `skill/tabotabo-ui` | The Claude skill, published at `/ui/skill/` |
| `androidApp`, `desktopApp`, `webApp`, `iosApp` | Platform entry points for the showcase |

```shell
./gradlew :desktopApp:run                       # showcase on desktop
./gradlew :webApp:wasmJsBrowserDevelopmentRun   # showcase in the browser
./gradlew :website:wasmJsBrowserDevelopmentRun  # website in the browser
./gradlew :androidApp:assembleDebug             # showcase on Android
./gradlew :tabotabo-ui:jvmTest -q               # library tests (common + Compose UI tests)
```

---

## License

The library is licensed under the [Apache License 2.0](LICENSE). Montserrat is bundled under the [SIL Open Font License 1.1](https://openfontlicense.org); its license ships with the fonts at `ui-lib/src/commonMain/composeResources/files/fonts/OFL.txt`.
