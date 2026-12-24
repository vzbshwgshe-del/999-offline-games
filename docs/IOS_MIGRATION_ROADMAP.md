# iOS-first / Android+iOS migration roadmap

## Current assessment

The checked-in application is an Android-only Jetpack Compose app. Its entry point uses Android activity APIs; persistence uses Android Room setup; resources and launcher assets are Android resources. This project cannot currently be opened as a working iOS app without a platform migration.

## Recommended target architecture

Use Kotlin Multiplatform (KMP) with Compose Multiplatform for shared UI where practical, while keeping platform-specific integrations behind interfaces.

### Shared module candidates (`shared/commonMain`)

1. Game catalog: game IDs, titles, descriptions, categories and catalog filtering.
2. Game rules/state: pure Kotlin rules and deterministic state transitions for games that do not depend on Android APIs.
3. Progress domain models: favorites, scores, play counts and settings data models.
4. Shared design tokens: colors, spacing, typography scale and component specifications.

### Platform-specific implementations

- `androidMain`: current Android activity integration, Android audio/haptics, Android persistence adapter.
- `iosMain`: iOS app entry point, UIKit/SwiftUI hosting as needed, AVFoundation haptics/audio, and a native persistence adapter.

### Migration sequence

1. Create a clean KMP project skeleton alongside the current Android app; do not replace the working Android source in-place.
2. Move only pure Kotlin models and catalog definitions into `commonMain` first.
3. Add shared unit tests for the 50 catalog entries, category totals and stable game IDs.
4. Extract game logic one game at a time, keeping Android UI adapters until the shared logic passes tests.
5. Port the home, favorites and settings screens to shared Compose UI or implement equivalent native iOS screens using the shared domain layer.
6. Add iOS-specific audio, haptics, local storage and lifecycle handling.
7. Test on iPhone simulator and physical device; then run Android regression tests.

## Compatibility guardrails

- Preserve all 50 existing game IDs and routes during migration.
- Keep the game catalog offline-capable; do not make gameplay depend on a network request.
- Keep save data versioned and provide a migration path before changing its schema.
- Avoid moving Android-only imports (`android.*`, Android Room, Android activity APIs) into `commonMain`.
- Do not delete the current Android implementation until both platform builds and regression tests pass.

## Acceptance criteria for the first iOS milestone

- iOS app launches and displays the 50-game catalog.
- Search and category filtering work offline.
- A game can be opened, played, exited and resumed without a crash.
- Favorites and at least one high-score path persist after relaunch.
- Audio/haptics respect settings and platform lifecycle.
- Android still builds and all existing game routes remain available.
