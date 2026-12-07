# STUDIEZ Polish: Live Liquid Glass, Readable Frosted Navigation, Clean-Slate Onboarding & Customizable Transitions

This update resolves the real-device visual and usability issues in STUDIEZ—making the Liquid Glass slider visibly transform surfaces live, ensuring the bottom navigation bar and side drawer stay crisp and frosted without underlying text bleeding through, tightening typography line-height and layout alignment, starting every new account in a true empty state (with an empty Mon–Fri timetable grid), and introducing a customizable **Transition** selector in Settings with three smooth motion styles.

---

## User Review & Critical Decisions

> [!IMPORTANT]
> All core preferences from our clarification are locked in below. The app launcher icon is intentionally left unchanged for now as requested and will be addressed in a later pass.

- **Confirmed Decision 1 — Clean-Slate New Accounts**: Newly signed-in accounts start with zero tasks, zero exams, zero focus sessions, and an **empty Mon–Fri / P1–P4 weekly timetable grid** with no pre-filled classes, showing the dedicated empty states (*"No tasks yet"*, *"No exams scheduled"*, *"Clear day ahead"*) right away.
- **Confirmed Decision 2 — Live Frosted Glass + Always-Readable Navigation**: The Liquid Glass slider (0% Clear to 100% Frosted) updates glass surfaces live as you drag over a subtle ambient background atmosphere, while the floating bottom bar and slide-out side menu stay permanently frosted and high-contrast so scrolled content never obscures labels or menu rows.
- **Confirmed Decision 3 — Customizable Transitions in Settings**: Settings adds a dedicated **Transition** customization control offering all three motion profiles—**Fluid Slide & Fade** (default), **Soft Lift & Fade**, and **Snappy Spring**—saved to the user's cloud profile and applied across screen navigation, sheets, and animated UI updates.

---

## 1. Overview & Core Concept

- **What It Does**: Elevates STUDIEZ from a functional prototype into a crisp, glare-free daily planner where every visual layer has clear depth, text never collides or bleeds through floating chrome, new users start with an uncluttered personal canvas, and every navigation motion feels tailored to the user's preferred animation style.
- **Target Audience / Persona**: Students using STUDIEZ on physical Android phones who want to plan their own semester from scratch—without deleting fake sample items—and customize how the app looks and moves.
- **Key Value**: Immediate readability on mobile screens, genuinely responsive Liquid Glass customization, distraction-free clean-slate onboarding, and smooth, personalized motion throughout the entire app.

---

## 2. User Experience & Visual Design

### Key User Flows
1. **Fresh Account First Sign-In**:
   - After Google Sign-In, the student lands on a clean **Home Dashboard** showing `0%` weekly goal, `0m` focus time, *"No upcoming exams"*, *"No tasks yet — tap Quick add to create your first task"*, and *"No classes scheduled today"*.
   - Opening **Tasks** shows the illustrated `No tasks yet` empty state with an `Add task` action.
   - Opening **Exams** shows `No exams scheduled` with `Add exam`.
   - Opening **Calendar** shows `Clear day ahead` with `Plan day`.
   - Opening **Timetable** shows a clean, ready-to-fill Monday–Friday (P1–P4) grid of `Free` slots that the student can tap to add classes or customize via `Edit table`.
2. **Live Liquid Glass Tuning in Settings**:
   - Inside **Settings → Appearance**, dragging the **Liquid glass** slider immediately updates an in-place glass preview and every glass surface across the app in real time (from `0%` crisp clear/translucent glass look to `100%` deep frosted glass with stronger tint, rim highlight, and elevated depth), then persists the final value to Firestore when released.
   - Even if the slider is dragged all the way down, the **Side Menu Drawer** and **Bottom Navigation Bar** automatically preserve frosted readability so background cards never overlay menu items or nav labels.
3. **Choosing a Transition Style**:
   - Inside **Settings → Appearance → Transition**, the student sees three clean selectable rows:
     - **Fluid Slide & Fade** *(Default)* — crisp horizontal slide paired with smooth opacity fade.
     - **Soft Lift & Fade** — gentle vertical rise with a soft cross-fade.
     - **Snappy Spring** — responsive spring physics with subtle scale/slide snap.
   - Selecting a transition immediately persists the preference and changes how screens, secondary pages, dialogs, and animated state changes move.

### Visual Identity & Theme
- **Aesthetic Direction**: Refined dark charcoal (`Charcoal`) and warm daylight (`Off-white`) Liquid Glass minimalism with signature STUDIEZ orange (`#FF7A1A`) accents and structured depth.
- **Ambient Background Atmosphere (Why Glass Now Visibly Works)**:
  - Previously, translucent dark cards sat over a flat single-color dark background, making opacity changes nearly invisible.
  - Adding subtle, restrained radial atmospheric glows behind the main workspace canvas (warm faint amber/stone bloom in the top corner and cool charcoal/sand bloom near the lower edge) gives translucent cards real visual depth to refract against—so sliding from `0%` to `100%` visibly shifts cards from airy translucent glass to rich frosted surfaces with crisp specular top edges and borders.
- **Always-Readable Floating Bottom Bar & Frosted Side Menu**:
  - **Bottom Navigation Bar**: Adds a soft vertical fade scrim behind the floating pill plus a solid-backed high-opacity frosted pill container, slightly compact horizontal padding, single-line non-wrapping labels with optimal spacing (`Home`, `Tasks`, `Timetable`, `Exams`, `Focus`), and extra bottom content clearance on every scrollable screen so list items never collide behind the bar.
  - **Side Menu Drawer**: Uses a dedicated frosted-glass container (`~96–98%` frosted surface fill with specular rim border) paired with a darker backdrop scrim (`~68%` black) behind the drawer—completely independent of the user's card transparency setting—so Home Dashboard text can never bleed through or appear overlaid on menu options.
- **Typography, Line Spacing & Alignment Polish**:
  - Increase `lineHeight` ratios across the entire typography scale (giving display, headline, title, body, and label styles generous vertical breathing room so wrapped lines never kiss or overlap).
  - Add consistent vertical gaps (`4–6dp` between stacked title/subtitle pairs, `12–16dp` inside cards) and explicit horizontal spacing (`12dp`) between left text columns and right badges/buttons (`weight(1f)` + `Spacer` + clean ellipsis) across Dashboard, Tasks, Exams, Timetable, Calendar, Focus, Side Drawer, and Settings.

### Interactive Feedback & Motion
- **Unified Motion Engine**: All `NavHost` route transitions (top-level tab switches, push/pop to Settings, Themes, Pricing, Edit Timetable, Account Security, and AI Assistant) read the active **Transition** profile from theme/state.
- **Micro-Interactions**: Smooth animated progress rings, animated active tab indicator pills, smooth `animateContentSize` on expanding/collapsing card sections, fluid drawer reveal, and crisp button press/ripple feedback across every interactive control.

---

## 3. Key Product Decisions & Trade-Offs

- **Decision 1 — Live Local Slider Preview + Commit-on-Release Persistence**
  - *Chosen Approach*: Hold a live local override value while the user drags the Liquid Glass slider so the whole app updates at 60fps, and write to Firestore once on `onValueChangeFinished`.
  - *Why*: Eliminates network lag while dragging and avoids spamming Firestore writes while guaranteeing immediate, unmistakable visual feedback.
  - *Alternatives Considered*: Writing to Firestore on every slider tick (wastes quota and feels laggy).

- **Decision 2 — Protected Frosted Chrome vs. Adjustable Content Cards**
  - *Chosen Approach*: Let the Liquid Glass slider control content cards and top surfaces across a rich visible range, while clamping the Bottom Navigation Bar and Side Navigation Drawer to an always-frosted, high-contrast minimum opacity with protective backdrop scrims.
  - *Why*: Directly fixes the real-phone legibility bug where scrolling content bled through tab text and the home screen showed through the open side drawer.
  - *Alternatives Considered*: Applying raw low opacity uniformly to navigation chrome (causes unreadable text overlap).

- **Decision 3 — Empty-Slate Onboarding with Ready-to-Use Mon–Fri Grid**
  - *Chosen Approach*: Create only the user profile document plus 5 blank weekday rows (Mon–Fri) and 4 period columns (P1–P4) when a new account signs in—zero sample tasks, exams, timetable classes, or focus logs.
  - *Why*: Matches the user's goal of a clean personal planner where empty states immediately invite the student to add their own real work, without forcing them to manually create Monday through Friday first.
  - *Alternatives Considered*: Seeding demo courses (clutters new users) or removing weekday rows entirely (adds unnecessary setup friction before tapping a class slot).

- **Decision 4 — Three Selectable Transition Presets Stored in User Profile**
  - *Chosen Approach*: Add a `transitionStyle` preference (`Fluid Slide & Fade`, `Soft Lift & Fade`, `Snappy Spring`) to the user's Firestore profile, validated by security rules and exposed in **Settings → Appearance → Transition**.
  - *Why*: Honors the user's request to offer all three transition styles with `Fluid Slide & Fade` as the default, synced across devices alongside theme and glass settings.

---

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

### System Architecture & Motion/Glass Flow

```
┌─────────────────────────────────────────────────────────────────────────┐
│                         Firestore User Profile                          │
│  themeName │ glassOpacity (0..1) │ transitionStyle │ alerts & waitlist  │
└──────────────────────────────────┬──────────────────────────────────────┘
                                   │ real-time snapshot + live preview state
                                   ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                StudiezTheme + Ambient Canvas Atmosphere                 │
│  • Ambient soft radial backdrop glows (Charcoal & Off-white)            │
│  • LocalGlassLevel (live 0.0..1.0) & LocalTransitionStyle               │
│  • Expanded Typography line-heights & spacing rhythm                    │
└───────────────┬───────────────────────────────┬─────────────────────────┘
                │                               │
                ▼                               ▼
┌───────────────────────────────┐ ┌───────────────────────────────────────┐
│   Protected Frosted Chrome    │ │        Animated Workspace Host        │
│ • Side Drawer (always frosted │ │ • NavHost transitions driven by       │
│   + rich dark backdrop scrim) │ │   Fluid Slide & Fade (default) /      │
│ • Floating Bottom Nav Bar     │ │   Soft Lift & Fade / Snappy Spring    │
│   (fade scrim + frosted pill  │ │ • Clean-Slate Empty States on Tasks,  │
│   + crisp non-clipping labels)│ │   Exams, Calendar, Dashboard, Focus   │
└───────────────────────────────┘ └───────────────────────────────────────┘
```

### Data Model & State
- **UserProfile (Firestore)**:
  - Retains all existing profile, theme, alert, and waitlist fields.
  - Adds optional `transitionStyle` string with allowed values: `"Fluid Slide & Fade"` (default), `"Soft Lift & Fade"`, and `"Snappy Spring"`.
  - Security rules (`firestore.rules`), schema blueprint (`firebase-blueprint.json`), and local emulator test suite (`firestore.test.js`) will be updated in lockstep and deployed via `DeployRules`.
- **Fresh-Account Bootstrap**:
  - New user initialization creates the user profile and the empty Mon–Fri / P1–P4 timetable grid structure only—no tasks, no exams, no timetable entries, and no focus sessions.
- **Live Glass Preview State**:
  - ViewModel holds an ephemeral `liveGlassOpacityPreview: StateFlow<Float?>` updated immediately during slider drag and cleared once saved on release, feeding directly into `StudiezTheme` so every screen and card responds instantaneously.

### Interactive Component & State Mapping
- **Settings → Liquid Glass Slider**:
  - `onValueChange` → updates live preview state immediately (instant visual change across glass cards + dedicated live preview chip inside the Appearance card).
  - `onValueChangeFinished` → persists `glassOpacity` to Firestore and clears the ephemeral preview override.
- **Settings → Transition Selector**:
  - Displays the three transition options (`Fluid Slide & Fade`, `Soft Lift & Fade`, `Snappy Spring`) with a concise description and orange active indicator.
  - Tapping an option immediately updates `transitionStyle` in Firestore and activates the matching navigation & UI animation specs across the app.
- **Bottom Navigation Bar & Scrollable Screens**:
  - Floating bottom bar sits over a protective bottom fade gradient with a solid-backed frosted pill and `navigationBarsPadding()`; every scrollable screen reserves clean bottom padding so the final card scrolls clearly above the bar.
- **Side Drawer**:
  - Always renders with an opaque frosted glass surface and rich scrim (`scrimColor`), cleanly isolating drawer items from the Home Dashboard underneath.
- **Verification**:
  - Update and run all Firestore emulator rules tests (`node --test firestore.test.js`), deploy updated rules via `DeployRules`, verify zero prohibited Firebase patterns, compile the Android APK cleanly, and run unit tests.
