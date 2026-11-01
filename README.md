# Rowerowy Mistrz

Android app to help children aged 9–12 learn Polish road-safety rules and prepare for the karta rowerowa.

## Project status

**Foundation / first-screen prototype.** The repository was initialized from an empty shell. The current home screen is a UI foundation, not a completed curriculum or official exam.

## Technology

- Kotlin + Jetpack Compose + Material 3
- min SDK 26; compile SDK 36; target SDK 36
- Gradle build and APK delivery through GitHub Actions
- Local-first progress storage will be introduced after the learning flow is validated

## Build

Open the project in Android Studio, or run the Android CI GitHub Actions workflow. The workflow runs unit tests, assembles a debug APK, and uploads the APK as an artifact. No local Android build is required for this project workflow.

## Documents

- [Technical specification](docs/TECHNICAL_SPEC.md)
- [Development plan](docs/DEVELOPMENT_PLAN.md)
- [Vibe-coding and repository workflow](AGENTS.md)

## Content principles

Learning screens and quizzes must be based on verified, current Polish regulations and reliable educational sources. Practice tests must be labelled as training simulations, not as an official exam form.
