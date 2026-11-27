# Abby — architecture notes

Living document. Each milestone adds the decisions it made.

## Package map (single Gradle module)

```
com.abby.app
├── AbbyApplication         @HiltAndroidApp
├── MainActivity            edge-to-edge, hosts AbbyApp
├── navigation/             AbbyApp (root NavHost), MainScaffold (tabs), Routes, AppViewModel
├── domain/repository/      OnboardingRepository
├── data/                   preferences/ (DataStore repos), di/ (Hilt modules)
├── core/
│   └── design/
│       ├── theme/          AbbyTheme · Color (palette + light/dark roles) · Type · Dimens
│       ├── component/      AbbySurface, AbbyCard, AbbyButton, AbbyIconButton, AbbyAvatar,
│       │                   FloatingPillNav, AbbyOrb, AbbyTopBar, EmptyState, WarmBackdrop
│       └── motion/         AbbyMotion tokens, reduced-motion detection, enter()/easing helpers
└── feature/
    ├── onboarding/
    │   ├── login/          LoginScreen, GlassLens, LensShader, Bubbles
    │   └── intro/          IntroScreen
    ├── home/               HomeScreen
    ├── conversations/ · memory/ · activity/   tab screens
    └── settings/           SettingsScreen
```

Planned, added only when a milestone needs them: `agent/`, `integrations/`, `domain/usecase`, Room under `data/`.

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
| D9 | **Design tokens via `AbbyTheme.*`** (colors, type, spacing, shapes, motion) | Screens never use hex values or raw sizes. Material 3's scheme is mapped from Abby's roles, so ripples, selection handles and dialogs match. |
| D10 | **Palette vs. roles** | `AbbyPalette` holds raw brand colours for artwork (orb, lens, bubbles) that looks the same in both themes. `AbbyColorScheme` holds semantic roles (`textSecondary`, `surfaceSunken`…) with light and dark values. |
| D11 | **Instrument Serif + Inter, bundled** (SIL OFL, licences in `assets/licenses/`) | Serif is Abby's *voice* (greetings, titles); sans is the *interface* (buttons, inputs, labels). Instrument Serif has one weight and is never faux-bolded. Inter is a variable font, so one file covers all weights. |
| D12 | **Reduced motion follows the system "Remove animations" setting** (`ANIMATOR_DURATION_SCALE == 0`, observed live) | Entrances become instant, `enter()` drops movement and blur, and ambient loops (orb float, backdrop drift) freeze. |
| D13 | **48 dp minimum touch targets in components** | `AbbyIconButton` draws a 44 dp circle inside a 48 dp target. Buttons use `heightIn(min = 56.dp)`, so they grow with the font size instead of clipping. |
| D14 | **Dark theme follows the system** | Warm charcoal canvas, the same yellow accent, smoky glass for the login lens, status-bar icons that flip automatically. It's a foundation: polish comes in M1.7. |
| D15 | **Two-level navigation.** Root `NavHost`: `OnboardingGraph(Login → Intro)` → `Main` → `Settings`. `Main` holds a nested `NavHost` for the four tabs under one `Scaffold` + floating pill nav. Routes are type-safe `@Serializable` objects. | Full-screen destinations (Settings, later Conversation) cover the tab bar naturally. Each tab keeps its own state (`saveState`/`restoreState`). Back from a tab goes to Home; back from Home exits. |
| D16 | **Start destination decided once, behind the native splash.** `AppViewModel` reads "onboarding complete" from DataStore; `installSplashScreen().setKeepOnScreenCondition` holds the splash until it's known. | No flash of the wrong screen, and returning users skip straight to Home. |
| D17 | **Onboarding flag lives behind `OnboardingRepository`** (domain interface, DataStore implementation bound with Hilt). | The ViewModel is unit-testable with a fake (`AppViewModelTest`), and storage can change without touching UI. |
| D18 | **Predictive back on** (`enableOnBackInvokedCallback`). Settings pushes with a short slide + fade, so the system back preview has something to show. Reduced motion → no transition. | Native Android 14+ back gesture. |
