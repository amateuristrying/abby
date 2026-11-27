# Abby — architecture notes

Living document. Each milestone adds the decisions it made.

## Package map (single Gradle module)

```
com.abby.app
├── AbbyApplication         @HiltAndroidApp
├── MainActivity            edge-to-edge, hosts AbbyApp
├── navigation/             app root + (M1.2) Navigation Compose graph
├── core/
│   └── design/
│       ├── theme/          AbbyTheme, AbbyColors
│       ├── component/      shared UI (WarmBackdrop, …)
│       └── motion/         easing + enter() helpers
└── feature/
    ├── onboarding/
    │   ├── login/          LoginScreen, GlassLens, LensShader, Bubbles, LoginButton
    │   └── intro/          IntroScreen
    └── home/               HomeScreen
```

Planned, added only when a milestone needs them: `domain/`, `data/`, `agent/`, `integrations/`, `feature/{conversations,memory,activity,settings}`.

## Decisions

| # | Decision | Why |
|---|---|---|
| D1 | **One Gradle module with package boundaries** | The app is ~1.6k lines. Splitting into modules would add build config without benefit. The packages are laid out so a later split is mechanical. |
| D2 | **AGP 9.5.3 · Gradle 9.9.3 · Kotlin 2.4.21 · Compose BOM 2026.11.01** | Current stable versions at M1.0. AGP 9 compiles Kotlin itself, so there's no `kotlin-android` plugin. |
| D3 | **compileSdk 37.2, targetSdk 36** | Compose 1.13 / Material 3 1.5 need the Android 17 QPR2 SDK to *compile*. `targetSdk` stays 36 until Android 17's runtime behaviour changes are tested on device. |
| D4 | **Version catalog** (`gradle/libs.versions.toml`) | One place for versions. Compose versions come from the BOM. |
| D5 | **Hilt from day one** | It's in the required stack, and adding it while there are no dependencies to wire is cheapest. |
| D6 | **Composer uses `TextFieldState`** | The state-based text API. Interaction Studio styles (Phase 2) will all render this one state, so switching style can't corrupt text, cursor, selection or IME composition. |
| D7 | **All visible text in `strings.xml`** | Localisation and accessibility. Styled names (yellow "Abby") are placed with a format slot, not by concatenating strings. |
| D8 | **Short-lived animation state lives in Composables** | Hold progress, lens reveal and entrance clocks are presentation, not business state. They're read inside `graphicsLayer {}` / draw lambdas to avoid recomposition on every frame. |
