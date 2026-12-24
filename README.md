# 999+ Offline Games

**Tagline:** No internet required  
**Current catalog:** 50 playable games

A single-player collection of 50 offline games built with Kotlin and Jetpack Compose. The app currently includes Arcade, Puzzle, Word & Quiz, and Board & Card categories, with local favorites, progress/high scores, sound effects, and haptic feedback.

## Current platform status

- **Android:** Existing native Android application (Jetpack Compose).
- **iOS:** Not implemented yet. The current Android app is not an iOS build; see [`docs/IOS_MIGRATION_ROADMAP.md`](docs/IOS_MIGRATION_ROADMAP.md).
- **Ads and premium:** Not integrated yet. See [`docs/MONETIZATION_ROADMAP.md`](docs/MONETIZATION_ROADMAP.md).

The `999+` text is the product brand. The currently available playable catalog is 50 games; store listings must state that count accurately until more games are added.

## Build (Android)

Open the project in a compatible Android Studio installation and allow Gradle sync. Use the included Gradle wrapper (`./gradlew :app:assembleDebug`) where a compatible JDK and Android SDK are installed. The project has not yet been verified by a clean build in this development environment.

## Project structure

- `app/src/main/java/com/example/data/` — catalog, models, persistence and offline content
- `app/src/main/java/com/example/games/` — game implementations and routing
- `app/src/main/java/com/example/ui/` — Compose screens, components and theme
- `docs/` — platform migration and release planning

## Safety of changes

Existing source files are retained. Do not remove user-created files (including any file named `no delete`) during future development.

## Build an Android APK using only a phone

This repository includes a GitHub Actions workflow at `.github/workflows/android-apk.yml`. It builds a debug APK in GitHub's cloud runner, so a computer is not required.

1. Push/upload this project to your GitHub repository, keeping all existing files.
2. Open the repository in your phone browser and select **Actions**.
3. Select **Build Android APK**, then tap **Run workflow** (or push to `main`).
4. Wait for the workflow to finish successfully.
5. Open that run, scroll to **Artifacts**, and download `999-offline-games-debug-apk`.
6. Extract the artifact ZIP and install `app-debug.apk` on your Android phone. Android may ask you to allow installs from your browser or file manager.

This is a **debug/test APK**, not a Play Store release. It must complete successfully before it can be called install-ready. This offline workspace could not run the build because it cannot reach the Gradle distribution host.

## Current scope

- Android is the first target for the usable test release.
- Ads and in-app purchases are intentionally deferred.
- iOS is not included in this Android APK build. The current app uses Android-only Jetpack Compose/Android APIs; an iOS port and Apple-device testing are still required.
