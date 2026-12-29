# Rowerowy Mistrz

Android app to help children aged 9–12 learn Polish road-safety rules and prepare for the karta rowerowa.

## Project status

**Training build under review (`1.0.0`, `versionCode = 2`).**
[Interface coverage](docs/CLAY_COVERAGE.md) · [Release audit](docs/RELEASE_AUDIT.md) · [Acceptance plan](docs/RELEASE_PLAN.md) · [Asset inventory](docs/ASSET_CHECK.csv)

Implemented offline-first educational modules:
- **Home dashboard** features a course shortcut, four illustrated tiles and a clay bicycle with the unlocked parts count. Open **Postępy i odznaki** for recommendations, rank, medals and badge details. The information button leads directly to sources and local progress reset.
- **Garaż rowerowy** lets children assemble a city bike, road bike, BMX, chopper, MTB or fatbike. The first five stages fit the basic components. Each of the 20 stages awards one part, and the six chapter medals add paint and special kits. Choosing a frame fits available matching components and removes incompatible parts. The rider can then customise each category. Garage selections share the local progress record. The Android CI artifact `rider-frames` includes garage screenshots and a collection sheet.
- **Trasa wyzwań**: Full 6-chapter, 20-stage sequential game course (warning triangles, crossings, priority signs, bike paths & R routes, prohibitions/orders/zones, railway crossings & T plates, all 10 interactive intersection scenarios, safety rules, equipment & 2026 helmet law) with chapter headers, 6 chapter medals, mini-theory cards, find-the-sign SVG picker, true/false, multiple-choice, graded exercises and chapter checkpoints (strict sequential unlock, 1–3 stars, retry of missed questions), haptics only (no audio).
- **Baza znaków i sygnałów** is a read-only reference. All 125 study cards, five lessons and 23 review questions are inside the 20 stages. Open a chapter, select a stage and use the continue button to return to a saved step. [Coverage](docs/ROUTE.md).
- **Baza znaków i sygnałów → Sygnały osoby kierującej ruchem** covers the officer's stance, changes, stopping and turns with illustrated examples and links to Polish legislation.
- **Skrzyżowania** starts the first unfinished mission in **Za kierownicą**. The first ten remain linked to the course. Seven additional missions cover officer instructions, including conflicts with priority signs and traffic lights. See [scenario inventory and sources](docs/RIDER.md).
- **Test próbny** has 10, 20 and 30-question sessions plus a mistakes review. Each tap submits one answer. Results, solutions and explanations are shown only at the end. The separate teaching quiz retains its immediate feedback and multiple-choice exercises.
- **Local progress persistence**: On-device storage of completed lessons, learned signs, completed scenarios, stage stars, quiz history, and missed questions (no account or ads, local learning data).

## Technology

- Kotlin + Jetpack Compose + Material 3 + AndroidSVG
- `minSdk = 26`, `compileSdk = 36`, `targetSdk = 36`
- Gradle build and APK delivery through GitHub Actions (`.github/workflows/android-ci.yml`)

## Build

Android CI captures the actual Compose screen with native Robolectric graphics. The separate `rider-frames` artifact contains portrait and landscape contact sheets of every mission, including side views and motion. The traffic sheet has empty cells where there is no preceding vehicle or pedestrian.

Open the project in Android Studio, or run the Android CI GitHub Actions workflow (`gradle --no-daemon testDebugUnitTest` and `gradle --no-daemon assembleDebug`). Release build configuration (`isMinifyEnabled = true`, `isShrinkResources = true`, ProGuard rules) is configured in `app/build.gradle.kts`.

## Documents

- [Technical specification](docs/TECHNICAL_SPEC.md)
- [Development plan](docs/DEVELOPMENT_PLAN.md)
- [Work log & handoff notes](docs/WORK_LOG.md)
- [Road sign catalog](docs/ROAD_SIGN_CATALOG.md)
- [Vibe-coding and repository workflow](AGENTS.md)

## Content principles

Learning screens and quizzes are based on verified, current Polish regulations and cite source URLs and checked dates. Practice tests are explicitly labelled as training simulations, not official exam forms.

## Trasa wyzwań po #171

Jedna mapa nauki, 20 etapów, 125 kart i 5 lekcji. Baza znaków i sygnałów służy do wyszukiwania. [Pokrycie i źródła](docs/ROUTE.md).

**Profil / Certyfikat** saves an optional nickname locally, separate from progress. Finish all 130 materials and 20 stages including the final exam to unlock an A4 course certificate. Saving and printing use Android system dialogs. This is not a cycling licence.

### Access and testing

Chapter 1 is free in full. Baza exposes 24 of 120 entries for free. Premium unlocks chapters 2–6 and the other 96 entries permanently. Practice tests, garage, profile, earned certificates and 17 riding missions stay available. Play Billing 8.3 uses the INAPP ID rowerowy_mistrz_premium. Without the Play Licensing public verification key (Gradle property rowerowyPlayPublicKey) checkout and restoration stay unavailable. No signing key belongs in that field. Store configuration, parental review and [release gates](docs/RELEASE_PLAN.md) are pending. Full-access Robolectric fixtures only exist in the test sources.

### First visit and navigation

The optional nickname stays in the existing no-backup profile. Skip with Pomiń or edit via Profil. The ? button opens help. On Trasa wyzwań, tap the yellow stop to resume or a completed stop to replay. Each lesson flows through its material and exercises without a second menu. Flags mark chapter checks at stages 4, 7, 10, 13 and 17 and the final exam at 20. Mapa returns to the path. Start goes home. Baza znaków remains a separate reference. The two-second launch ride runs alongside local loading and skips Activity restoration.

### Reading and practice

START and META mark the ends of the route. The bike follows stage progress. A locked stop explains the previous step or opens information for a guardian. Use Wstecz and Dalej to read one illustrated sign, gesture or rule at a time. Only answers count toward mastery. Short quizzes are distinct from the chapter checks and final exam.
