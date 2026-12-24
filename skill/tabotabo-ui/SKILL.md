---
name: tabotabo-ui
description: Build Compose Multiplatform or Jetpack Compose UIs with the Tabotabo UI design system (io.github.tabotabodev:tabotabo-ui). Use when adding the dependency, theming an app with TabotaboTheme, or building screens from its emphasis text, outlined buttons and cards, pills, ScreenScaffold layouts, motion and settings components, and whenever a project already depends on tabotabo-ui, even if the request doesn't name the library.
---

# Tabotabo UI

Tabotabo UI is a minimal, editorial design system for Compose Multiplatform (Android, iOS, Desktop, JS, Wasm) and plain Jetpack Compose apps. Type, one random hue, and spacing carry the design. **Build screens from the library's components instead of restyling Material ones by hand.** The components already apply the rules below.

- Website: https://tabotabodev.github.io/ui/
- API reference: https://tabotabodev.github.io/ui/api/
- Source: https://github.com/tabotabodev/ui

## Install

```kotlin
// KMP: shared module build.gradle.kts
kotlin { sourceSets { commonMain.dependencies { implementation("io.github.tabotabodev:tabotabo-ui:0.3.1") } } }

// Android only: app/build.gradle.kts
dependencies { implementation("io.github.tabotabodev:tabotabo-ui:0.3.1") }
```

The repository needs `mavenCentral()`. Android `minSdk` is 29 and `compileSdk` is 37.1 or later; Kotlin is 2.5 and Compose Multiplatform 1.13 or later. Compose runtime, foundation, ui and material3 come in as `api` dependencies, so don't add them again for the library's sake.

## Set up the root

```kotlin
enum class AppearanceChoice { Light, Dark, System }

@Composable
fun App() {
    var appearance by rememberSaveable { mutableStateOf(AppearanceChoice.System) } // the app persists this
    val hueState = rememberHueState()                                              // new random hue per launch
    TabotaboTheme(
        darkTheme = when (appearance) {
            AppearanceChoice.Light -> false
            AppearanceChoice.Dark -> true
            AppearanceChoice.System -> isSystemInDarkTheme()
        },
        hueState = hueState,
        systemBars = rememberSystemBarsAppearance(), // platform hook, or null
    ) { /* screens */ }
}
```

- **`darkTheme` is required.** The library never reads the OS setting and has no "System" value. The app resolves the user's choice.
- **The app persists the appearance and the color; the library stores nothing.** `hueState.choice` is a `ColorChoice`: `Random` (default, a new hue per launch; `hueState.shuffle()` goes back to it), `Custom(hue)` ("My choice", set by the slider) or `Fixed(id, hue, label)` (the app's own option). Save it in `onColorChoiceChange`: nothing for `Random`, `hue.degrees` for `Custom`, the `id` for `Fixed`. Restore it with `rememberHueState(savedChoice)`, or `hueState.select(savedChoice)` if it loads later.
- **Fixed color:** if the app has its own color, use `TabotaboTheme(hue = Hue(210f), darkTheme = …)` or `hue = brandColor.toHue()`, and leave out the color controls. To offer that color next to a random one, add it to `colorOptions` instead. Only the hue is taken, so `primary` is rarely the exact brand color.
- **System bars:** implement `SystemBarsAppearance` per platform. On Android, flip the light/dark status- and navigation-bar icons from `colors.isDark`. Pass `null` where there's nothing to tint.
- **Theme values** come from `TabotaboTheme.colors` / `.typography` / `.dimensions` / `.motion`, like `MaterialTheme`. A restyled `MaterialTheme` is installed underneath, so stray M3 components still follow the scheme.

## Design rules (follow them in custom UI too)

1. **Montserrat only.** Weight and color create hierarchy. Use `TabotaboTheme.typography` roles (`heroTitle`, `headline`, `screenTitle`, `body`, `caption`, `label`, `buttonLabel`, `footnote`, `factTitle`); never set a font per element.
2. **Headlines emphasise a key phrase:** every hero, headline and title is Light + Bold: baseline words in Light and the accent color, the key phrase in Bold and primary. A single-word title is emphasised whole.
3. **One hue.** Use the color roles: `background`, `surface`, `primary`, `accent` (baseline text), `muted` (subtitles), `outline` (soft card / dialog / tag borders), `outlineStrong` (3:1 borders of interactive controls), `disabled`, and `primaryMuted` / `onPrimaryMuted` (a tinted fill behind a changeable value, and its text). Error colors are Material's own (`MaterialTheme.colorScheme.error`). Don't hard-code colors. For things that must be told apart (people, chart series), use `colors.distinct(index)`.
4. **Outlined, not elevated.** No shadows, glows, gradients, illustrations or decorative icons. To draw attention to a card, highlight it: `TabotaboCard(highlighted = true)` turns its outline primary. Corners come from two tokens in `TabotaboTheme.dimensions`: `buttonCorner` (32dp) for buttons and options, `cardCorner` (16dp) for cards, dialogs and sheets. Never hard-code a radius.
5. **Left-aligned** text, titles, cards and lists. Center only buttons and a screen's single focal object.
6. **No layout shifts.** Reserve space for text that changes length (`minLines`) and for things that come and go.
7. **Motion is expected but purposeful:** typewriter headlines, pop-in values, animated highlights, a pulse while working, and a bounce only for celebrations.
8. **Every size is on one scale.** Prefer the spacing tokens. For any other `dp`, use a power of two (1, 2, 4, 8, 16, 32, 64, 128, 256, 512, 1024) and, if none fits, an anti-prime (6, 12, 24, 36, 48, 60, 120, 180, 240, 360, 720). Round computed sizes with `DimensionScale.nearest(size)`. Font sizes (use the type roles) and the 600dp tablet breakpoint are exempt.

## Which API for which need

| Need | Use |
|---|---|
| Screen skeleton (portrait / landscape / web) | `ScreenScaffold(header, actions, webLayout) { content }` |
| Screen title + subtitle + back arrow | `ScreenHeader(onBack, subtitle) { UnfocusedText("Plan the"); FocusedText("trip") }` |
| Headline that types in once | `TypewriterText { … }`; control it with `rememberTypewriterState(key, startDelay, onFinished)` |
| Static emphasis line | `EmphasisText { … }`, `ScreenTitle { … }`, `HeroTitle { … }` |
| Translatable emphasis | `Formatted(stringResource(Res.string.x), focused = "trip")` with a single `%s` |
| Muted line under a headline | `Subtitle(text, minLines = …)` |
| Title/value fact ("App version" / "1.2.0") | `Fact(title, value)` |
| Main / secondary actions | `ActionStack { PrimaryButton(text, onClick); SecondaryButton(text, onClick) }` |
| Bare icon action (back, info, gear) | `IconAction(onClick, contentDescription) { icon }` |
| Outlined icon-only button | `TabotaboIconButton(onClick, contentDescription) { icon }` |
| Card | `TabotaboCard(highlighted, onClick) { … }` |
| 2–3 way choice | `SelectablePillRow(options, selected, onSelect, label)` |
| A setting's value that opens a sheet to change it | `TabotaboComboBox(options, selected, onSelect, label) { title DSL }`; pass a `Set` and `onSelectionChange` for several values; `dismissOnOptionSelection = true` closes on pick |
| An on/off setting | `TabotaboSwitch(checked, onCheckedChange, trueText = "On", falseText = "Off")`; if the texts don't say what it controls, set `contentDescription` |
| Small status label ("Beta", "New") | `Tag(text, color)` |
| Dialog | `TabotaboDialog(onDismissRequest, confirmText, onConfirm, dismissText) { title DSL } { content }` |
| Sheet that asks for a decision | `TabotaboBottomSheetAlert(onDismissRequest, description, icon, title = { title DSL }) { dismiss -> buttons }` |
| Sheet that tells something, with an OK button | `TabotaboBottomSheetMessage(onDismissRequest, description, icon, okText) { title DSL }` |
| Pick one from a list | `TabotaboBottomSheetSingleOptionSelector(onDismissRequest, options, selected, onSelect, label) { title DSL }` |
| Pick several from a list | `TabotaboBottomSheetMultipleOptionSelector(onDismissRequest, options, selected, onSelectionChange, label) { title DSL }` |
| Sheet with custom content | `TabotaboBottomSheet(onDismissRequest) { dismiss -> … }` |
| Selectable option with a tick | `TabotaboOptionItem(text, selected, onClick, icon = …)` |
| List of cards | `CardList(items, key) { item -> TabotaboCard { … } }` inside the scaffold's content |
| Changing value that should pop in | `PopInContent(targetState = value) { Text("$it") }` |
| Working / thinking label | `Modifier.pulse(active)` |
| Celebration (a milestone) | `Modifier.celebrate(trigger)` |
| Settings screen pieces | `AppearanceSetting(…, hueState = hueState, colorOptions = …, onColorChoiceChange = …)` (appearance, then color: combo box + shuffle button, hue slider), `ColorSetting(hueState)`, `HueSlider(hue, onHueChange)`, `ShuffleColorsButton(hueState)`, `ShuffleColorsIconButton(hueState)`, `SettingsSection`, `Fact` |
| Custom outlined shape | `Modifier.outlined(color, width, shape)` |
| Reduced motion | `TabotaboTheme(motion = TabotaboMotion.Reduced)` |
| Tablet spacing | `TabotaboTheme(dimensions = TabotaboDimensions.default(SizeClass.Expanded))` |

## Screen template

```kotlin
@Composable
fun PlanScreen(onBack: () -> Unit, onContinue: () -> Unit, isWeb: Boolean) {
    ScreenScaffold(
        webLayout = isWeb,
        header = {
            ScreenHeader(onBack = onBack, backContentDescription = "Back", subtitle = "Pick a destination and dates.") {
                UnfocusedText("Plan the")
                FocusedText("trip")
            }
        },
        actions = { PrimaryButton("Continue", onClick = onContinue) },
    ) {
        CardList(items = destinations, key = { it.id }) { place ->
            TabotaboCard(Modifier.fillMaxWidth(), highlighted = place == selected, onClick = { selected = place }) {
                Text(place.name, color = TabotaboTheme.colors.accent, style = TabotaboTheme.typography.labelLarge)
                Subtitle(place.summary)
            }
        }
    }
}
```

Every app ships a **Settings** screen with an `AppearanceSetting` (Light / Dark / System, plus the color via `hueState`) and an **About** section of `Fact`s, each with a plain-language description.

## Gotchas

- Emphasis text is built from segments, not from strings with markup. Spacing between segments is automatic: no space goes before punctuation; use `NoSpace()` or `Space(n)` to override. `Formatted` requires exactly one `%s`.
- `TypewriterText` reveals each distinct text once per state. Recomposition and configuration changes don't replay it, but new text does. Use `state.restart()` to replay.
- To switch light and dark, keep one `HueState`. Two separate `randomDarkColorScheme()` / `randomLightColorScheme()` calls produce unrelated colors.
- Show a bottom sheet like a dialog (`if (open) TabotaboBottomSheetAlert(…)`), and close it from its own buttons with the `dismiss` they're given. Setting `open = false` there skips the slide-out.
- `TabotaboBottomSheet` scrolls its content. Pass `scrollable = false` when the content is a `LazyColumn`.
- Buttons fill the width only inside `ActionStack`; elsewhere, pass a modifier.
- With `webLayout = true` the scaffold already scrolls. Don't add `verticalScroll` to its content, and `CardList` switches to a responsive grid.
- In landscape the content pane and the header/actions pane scroll independently. Keep the content scrollable (e.g. `CardList`) rather than fixed-height.
- On the web, open Settings from a header `IconAction` (gear) instead of a full-width button.
