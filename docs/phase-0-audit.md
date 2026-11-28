# Abby — Phase 0 audit & Phase 1 plan

_Audited 28 Nov 2026 against the Master Product & Engineering Brief._

## 1. What exists today

| Area | State |
|---|---|
| Language / UI | 100% Kotlin + Jetpack Compose. No WebView, no hybrid code. ✅ |
| Size | 1 Gradle module, 8 Kotlin files, ~1,560 lines. 19 vector drawables. |
| Builds | `./gradlew clean :app:assembleDebug` succeeds. Ran on a Pixel 7 emulator (Android 16 / API 36). Not yet run on your real Pixel. |
| Screens | **Login** (press-and-hold glass lens → "Meet Abby" → Google / email buttons), **Intro** ("Hi, I'm Abby" → four example requests), **Home** (header, orb, greeting, 4 cards, composer, floating pill nav). |
| Navigation | A `Crossfade` over an enum (`Login → Intro → Home`) in `MainActivity`, saved with `rememberSaveable`. No back stack, no Navigation Compose. |
| Toolchain | Gradle 8.14.3, AGP 8.6.1, Kotlin 2.0.21, Compose 1.7.3, Material 3 1.3.0. Versions hard-coded in `app/build.gradle.kts`. No version catalog. |
| Version control | **Not a git repository.** |
| Tests | None. |

### What's good and should be kept
- **The visual identity works.** Warm cream, yellow accent, serif headlines, soft glows and the floating nav already match the design direction.
- **Animation is cheap to draw.** Animated values are read inside `graphicsLayer {}` / `Canvas` lambdas, so most frames skip recomposition. The lens refraction uses a native AGSL `RuntimeShader` (Android 13+).
- **Edge-to-edge is already on**, with transparent system bars and inset padding.
- **No business logic hides in the UI.** There is barely any business logic yet, so restructuring now is cheap.

## 2. Problems found (ranked)

| # | Problem | Why it matters | Where |
|---|---|---|---|
| 1 | **Most controls do nothing.** Bell, avatar, all 4 cards, `+`, attach and mic are inert. Tabs only move the highlight. Send just clears the text. | Breaks brief rule 9 (buttons that look functional but aren't). | `HomeScreen.kt` |
| 2 | **Login buttons are fake.** "Continue with Google" signs nobody in. It just plays the intro. | Breaks rule 8 (fake integrations presented as working). | `MainActivity.kt` |
| 3 | **The keyboard covers the composer.** There is no `imePadding()` and the Home column doesn't scroll. | Typing is the core interaction. | `HomeScreen.kt` |
| 4 | **Press-and-hold is the only way in.** No TalkBack / Switch Access alternative, no reduced-motion path, and the 12 s intro can't be skipped and replays on every login. | Accessibility, and annoyance after the first run. | `LoginScreen.kt`, `IntroScreen.kt` |
| 5 | **Layout breaks at large font sizes, in landscape and on small screens.** Fixed heights (nav 76 dp, buttons 56 dp), `softWrap = false` labels, weighted `Column` with no scroll, and the manifest locks portrait. | The brief requires dynamic font scaling, landscape and adaptive layouts. | `HomeScreen.kt`, `AndroidManifest.xml` |
| 6 | **No architecture.** No ViewModels, DI, repositories or real navigation. | Fine for a prototype, but every later phase needs them. | — |
| 7 | **No real design system.** Colours sit in one object. Typography is ad hoc and uses the system Noto Serif, not a chosen display serif. No spacing, shape, elevation or motion tokens, and no dark theme. | Every new screen would copy values by hand. | `ui/theme/` |
| 8 | **Toolchain is behind.** AGP 8.6.1 doesn't officially support `compileSdk 36` (a flag suppresses the warning). No version catalog. | Upgrading is cheapest now, while the code is small. | Gradle files |
| 9 | **Strings are hard-coded** in Kotlin (no `strings.xml`). Status bars are forced light. | Localisation, dark mode. | Everywhere |
| 10 | **`LoginScreen.kt` is 700 lines** that mix gesture handling, the lens, bubbles and buttons. | Hard to maintain. | `LoginScreen.kt` |
| 11 | **Not under version control.** | You can't review or roll back a milestone. | — |

## 3. Architecture decisions for Phase 1

1. **One Gradle module for now, with strict package boundaries** (`core/`, `feature/`, `domain/`, `data/`, `agent/`, `integrations/`), as the brief suggests. Splitting into Gradle modules is worth it later, when build times or team size justify it. Doing it now would only be ceremony. The packages are organised so a later split is mechanical.
2. **Upgrade the toolchain once, at the start of Phase 1.** Current stable versions (checked on Maven today):
   - AGP 9.5.3, Kotlin 2.4.21, Compose BOM 2026.11.01
   - Navigation 2.10.2, Lifecycle 2.11.1, Hilt 2.60.1, KSP 2.3.14
   - Room 2.8.5, DataStore 1.3.0, WorkManager 2.12.0, kotlinx-serialization 1.13.0

   AGP 9 is a major version: it builds Kotlin itself (no separate `kotlin-android` plugin) and needs Gradle 9. I'll confirm the exact compatible set while doing it, and only add the libraries each milestone needs.
3. **MVVM + one-way data flow.** Each screen gets a `ViewModel` that exposes an immutable `UiState` through `StateFlow` and receives events. Composables only render and forward events.
4. **Hilt and Navigation Compose with type-safe `@Serializable` routes** from the first milestone. Predictive back is turned on in the manifest.
5. **Short-lived UI animation state stays in Composables** (hold progress, lens reveal). That's presentation, not business logic.
6. **Mock AI is visibly labelled.** A `ChatEngine` interface gets a `PreviewChatEngine` that streams scripted replies through `Flow`. The conversation screen shows a "Preview replies" tag until the real provider router arrives in Phase 3. The interface is shaped for streaming, cancellation and errors now, so Phase 3 only swaps in a new implementation.
7. **Every control does something real, or isn't shown.** Real native features that need no backend get used now:
   - Android **Photo Picker** for attach (no permission needed)
   - **System speech recognition** for the mic (with a fallback message if the device has none)
   - Navigation for bell, avatar, cards and tabs

## 4. Phase 1 plan — milestones

Each milestone ends with a build, installing on your Pixel, screenshots, and a short report of what works and what's still mocked.

**M1.0 Foundation (no visual change)**
- Set up git with an initial commit.
- Move all versions into `gradle/libs.versions.toml` and upgrade the toolchain.
- Add Hilt (`AbbyApplication`) and move strings into `strings.xml`.
- Restructure packages and split `LoginScreen.kt` into lens, bubbles and buttons.
- *Done when:* the app looks and behaves exactly the same.

**M1.1 Design system (`core/design`)**
- Tokens: colours (light, plus a dark foundation), typography (bundled display serif + sans), spacing, shapes, elevation, and motion with reduced-motion support (reads the system animation scale).
- Components: `AbbyButton`, `AbbyIconButton` (48 dp minimum touch target), `AbbyCard`, `AbbySurface`, `AbbyTopBar`, `FloatingPillNav`, `AbbyOrb`, `EmptyState`.
- Rebuild Home with these components and nothing else.

**M1.2 Navigation shell**
- Routes: `Onboarding` (Login, Intro) → `Main` (Home, Conversations, Memory, Activity) plus `Settings` and `Conversation(mode, draft)`.
- Save "onboarding done" in DataStore so the intro plays once and can be skipped.
- Back gestures, predictive back and process recreation all work.

**M1.3 Home, properly wired** — done (branch `m1.3-home-wiring`; see architecture D19–D25)
- `HomeViewModel` and `HomeUiState`.
- Composer works with the keyboard (`imePadding`, scrolling layout).
- Cards open a Conversation in the matching mode (Brainstorm / Write / List / Plan).
- Send opens a Conversation with the typed text; attach opens the Photo Picker; mic uses speech recognition; bell opens Activity; avatar opens Settings.
- Layout works in landscape, at 200% font size and on small screens.

**M1.4 Conversation screen (mock AI)** — done (branch `m1.4-conversation-engine`; see architecture D26–D30)
- Domain models: `Conversation`, `Message`, `SessionMode`.
- `ChatEngine` interface with the labelled preview implementation, and an in-memory repository (Room arrives in Phase 3).
- Streaming replies with stop, retry and copy. Message list with stable keys. Loading and error states.

**M1.5 Conversations, Memory, Activity, Settings** — done (branch `m1.5-screens`; see architecture D31–D35; Memory/Activity deliberately without ViewModels, D33)
- Real screens with their own ViewModels.
- Conversations lists this session's chats. Memory, Activity and Settings show honest empty states that explain what's coming. No fake data.

**M1.6 Onboarding: accessible and honest** — done (branch `m1.6-onboarding-a11y`; see architecture D36–D39)
- A TalkBack action and a plain "Continue" button as alternatives to press-and-hold.
- A reduced-motion version of the lens and intro.
- Login buttons say plainly that sign-in isn't connected yet in the preview build. Real Supabase auth comes in Phase 3.

**M1.7 Quality pass**
- Check dark mode, landscape, 200% font, TalkBack labels and contrast.
- Unit tests for ViewModels and Compose UI tests for the main journeys (onboarding → home → card → conversation → back).
- Profile on the Pixel for jank.

**Out of Phase 1 (on purpose):** Supabase, auth, Room, real AI providers, memory, reminders and other integrations, and the composer styles beyond Editorial (Interaction Studio is Phase 2). The composer is built in M1.3/M1.4 around one canonical `TextFieldState`, so the Phase 2 styles plug in without a rewrite.

## 5. Decisions I need from you

1. **Display serif.** It will be bundled in the app (all free OFL fonts). My recommendation is **Instrument Serif**: it's closest to your mock-up's high-contrast editorial headline. Alternatives are Newsreader (softer, better at small sizes) and Fraunces (warmer, more playful). The interface font would be **Inter**.
2. **Toolchain upgrade to AGP 9 / Kotlin 2.4 in M1.0.** My recommendation is yes. Staying on AGP 8.x means a second, more painful migration later.
3. **Your Pixel.** Turn on Developer options → USB debugging and connect it with a cable. From M1.0 on I'll install and check every milestone on it.
