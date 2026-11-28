# Abby — architecture notes

Living document. Each milestone adds the decisions it made.

## Package map (single Gradle module)

```
com.abby.app
├── AbbyApplication         @HiltAndroidApp
├── MainActivity            edge-to-edge, hosts AbbyApp
├── navigation/             AbbyApp (root NavHost), MainScaffold (tabs / rail), Routes, AppViewModel
├── domain/
│   ├── chat/               ChatEngine (interface), ReplyCoordinator
│   ├── model/              SessionMode, Conversation, Message, Author, MessageStatus, AppearanceSettings
│   └── repository/         OnboardingRepository, SettingsRepository, ConversationRepository
├── data/                   preferences/ (DataStore: onboarding, settings), conversation/ (in-memory), chat/ (PreviewChatEngine),
│                           di/ (Hilt modules: DataModule, ChatModule + @ApplicationScope)
├── core/
│   └── design/
│       ├── theme/          AbbyTheme · Color (palette + light/dark roles) · Type · Dimens
│       ├── component/      AbbySurface, AbbyCard, AbbyButton, AbbyIconButton, AbbyAvatar,
│       │                   FloatingPillNav (bar or rail), AbbyOrb, AbbyTopBar, EmptyState,
│       │                   WarmBackdrop, AbbySnackbarHost, ImageThumbnail, AbbyConfirmDialog,
│       │                   TabPage + CenteredScroll
│       ├── motion/         AbbyMotion tokens, reduced-motion detection, enter()/easing helpers
│       └── a11y/           TalkBack detection, calm mode
└── feature/
    ├── onboarding/
    │   ├── login/          LoginScreen, GlassLens, LensShader, Bubbles
    │   └── intro/          IntroScreen
    ├── composer/           AbbyComposer (stateless), ComposerInputs (Photo Picker, speech), dictation
    ├── home/               HomeScreen, HomeViewModel
    ├── conversation/       ConversationScreen, ConversationViewModel, mode → icon/label mapping
    ├── conversations/      tab list + ConversationsViewModel
    ├── memory/ · activity/ explainers (no ViewModel until there's data, see D33)
    └── settings/           SettingsScreen, SettingsViewModel, LicencesScreen
```

Planned, added only when a milestone needs them: `agent/`, `integrations/`, `domain/usecase`, Room under `data/`, the model router (Phase 3).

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
| D19 | **One stateless `AbbyComposer`, the draft owned by the ViewModel.** Each screen's ViewModel holds its `TextFieldState`, saved through `SavedStateHandle.saveable(TextFieldState.Saver)`. | The draft (and the mode and photos) survives rotation and process death (checked with `kill -9`). Home and Conversation render the same component; Phase 2 styles can swap the look over the same state (D6). |
| D20 | **Conversations live in memory for now** (`InMemoryConversationRepository` behind `ConversationRepository`). The Conversations tab and each chat say so in plain words. A chat that no longer exists (after process death) shows "This chat is gone" instead of crashing. | Cards and Send need somewhere real to go in M1.3. Persistence is Phase 4 (Room), and swapping the binding won't touch callers. |
| D21 | **No fake replies** (superseded in M1.4 by D27: replies now come from a clearly labelled preview engine). | The brief forbids presenting fake integrations as working. |
| D22 | **Photos via the system Photo Picker; voice via `RecognizerIntent`.** No storage or microphone permissions. A persistable read grant is taken on each picked photo so it still loads after the activity closes. `AbbyApplication` releases leftover grants at startup, since in-memory chats don't outlive the process. Voice checks for a recogniser first (`<queries>` in the manifest) and explains when there isn't one. | Fewest permissions and system UI the user already trusts. The grant cleanup must go when chats are persisted. |
| D23 | **Keyboard: the composer is padded by max(tab bar space, keyboard + gap)** via `WindowInsets.ime.add(…).union(…)`; `adjustResize`. The tab bar keeps its space but fades while the keyboard is up. | The composer stays still until the keyboard reaches it, then rides up with it. No jump when the bar hides. |
| D24 | **Adaptive layout without a new dependency.** Home scrolls when it doesn't fit (large fonts, keyboard), with free space spread by a small weighted `Arrangement`. In short, wide windows (height < 480 dp, landscape) the pill nav becomes a side rail and Home splits into two panes. The login lens plays on a portrait-shaped stage; the intro clock and the login reveal survive rotation. The portrait lock is gone. | Phones in landscape, 200% font and split-screen all work. `BoxWithConstraints` is enough; the window-size-class library can come in M1.7 if tablets need it. |
| D25 | **Repeat taps are ignored while a conversation is opening.** | A double-tapped card opens one chat, not two. |
| D26 | **`ChatEngine` is the seam for AI.** `reply(ChatRequest(mode, history)): Flow<String>`: text pieces, completes when done, throws on failure, cancellation stops it. It only produces text; it can't act on the phone. | Provider-independent. The Phase 3 model router implements the same interface; nothing above it changes. The no-actions rule keeps "the LLM never calls Android APIs directly". |
| D27 | **`PreviewChatEngine` until Phase 3.** It understands nothing: every reply opens with "This is a preview reply…", then a fixed mode-shaped sentence quoting the user. Its messages carry `preview = true`, shown as a "Preview reply" tag, and the chat shows a standing notice. Copy is in string resources. Debug builds only: `#fail` in a message makes it fail part-way, to exercise error/retry by hand. | Lets streaming, stop, retry and copy be built and tested for real without pretending to be AI. |
| D28 | **`ReplyCoordinator` runs replies in an app-wide scope**, one per conversation. The status written is what actually happened: `Complete` only if the engine finished, `Stopped` on cancel (text so far kept), `Failed` on error. Trailing whitespace is trimmed when a reply ends. | A reply keeps going if you leave the chat (checked on the emulator); Stop works from anywhere. "Don't claim success without verifying" applies to the engine too. |
| D29 | **Conversation UI.** Your messages in bubbles; Abby's as plain text on the canvas. Send turns into Stop while replying. Copy on every finished reply (Android 13+ shows its own clipboard confirmation; older versions get a snackbar); Retry on the latest reply, "Try again" after a failure. Text is selectable. Stable keys and content types on every list item. | Familiar chat patterns; nothing that looks tappable is inert. |
| D30 | **Follow the reply unless the user scrolled up.** A flag changes only when the user scrolls (off when dragging up, on again at the bottom or on send); a zero-height end item is the scroll target, indexed from the data. | Checking "am I at the bottom?" after each piece raced with layout and stopped following on its own. |
| D31 | **Appearance is a setting, applied at the root.** Theme (System / Light / Dark) and "Reduce motion" live in DataStore behind `SettingsRepository`. `MainActivity` picks the theme, sets the system-bar icon style to match it (not the system's), and ORs the motion choice with Android's own setting. The splash waits until settings are read. | No flash of the wrong theme on launch. "Reduce motion" can only add calm: when Android has animations off, the switch shows on and locked, with a reason. |
| D32 | **Destructive actions confirm first.** Deleting a chat (row ⋮ → Delete chat) and "Delete all chats" go through `AbbyConfirmDialog`, which names what goes and says it can't be undone; Cancel is the default. Any running reply for those chats is stopped first. | The brief: destructive operations need explicit confirmation. Stopping first means a finishing reply can't write into a deleted chat. |
| D33 | **Memory and Activity have no ViewModel or repository yet.** They explain, in plain points, how each will behave (asks before saving uncertain things; everything listed and editable; actions that send, share, buy or delete wait for your OK; nothing reported done until checked). Deviation from the M1.5 plan: a ViewModel with nothing to hold would be an empty abstraction. | They get both with their data (Memory: Phase 4; Activity: Phase 5). The points are the brief's own rules, so they're promises the later phases must keep. |
| D34 | **Settings shows only what works.** Features that don't exist yet are a plain, non-tappable list under "Not available yet". About shows the version as a preview build. Licences: full OFL text for the bundled fonts, the Apache 2.0 notice for libraries. | Nothing that looks like a control does nothing. |
| D35 | **One-line labels shrink to fit** (nav tabs, theme picker) with `TextAutoSize`, floored in dp so the floor doesn't itself grow with the font scale. | 200% font without words breaking mid-way. |
| D36 | **Calm mode = reduced motion OR TalkBack** (`rememberCalmMode()`, both observed live). Login: no press-and-hold, the resting lens is hidden, a Continue button reveals the welcome (instantly under reduced motion, animated under TalkBack alone). Intro: one still screen — greeting, "Soon you'll be able to ask things like:", the four prompts — and a Continue button instead of a timer. | Press-and-hold is hard with a screen reader or motor impairments, and a timed, self-advancing sequence fails people who read slowly or with TalkBack (WCAG 2.2.1). Checked with real TalkBack on the emulator. |
| D37 | **Press-and-hold always has alternatives.** A visible Skip (top right) and an accessibility custom action ("Continue") do the same as holding. | Switch Access and voice users, and anyone who'd rather not hold. |
| D38 | **What TalkBack reads matches what's visible.** The faded splash line, the hidden lens text and the not-yet-revealed headline are removed from semantics; "Meet Abby." is a heading. | Before this, TalkBack focused an invisible line after the reveal. |
| D39 | **The login says sign-in isn't connected.** Under the buttons: "Sign-in isn't connected in this preview. Both buttons continue without an account." The calm intro frames the prompts as things you'll *soon* be able to ask. | No fake integrations presented as working. Real sign-in is Phase 3. |
