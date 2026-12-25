# Kotlin Multiplatform and iOS preparation

## Current state

The app is currently a single Android application module using AndroidX
Lifecycle, Room, SharedPreferences, Android `Context`, Android window/display
APIs, and Jetpack Compose. Game screens are Compose UI and are routed from
`GameRouter`; `GameSessionCallbacks` connects the game screens to Android
audio/haptic feedback and persisted results. There is no Kotlin Multiplatform
module, iOS application target, or iOS build in this repository.

The Android application ID, all existing game implementations, Room database,
and signing configuration remain Android-specific and should stay operational
while shared code is extracted incrementally.

## Suggested migration sequence

1. Establish an iOS build machine (macOS with Xcode) and select compatible
   Kotlin Multiplatform and Compose Multiplatform plugin versions before
   changing the Gradle plugin graph.
2. Extract deterministic game rules, scoring, and model types into a `:shared`
   module's `commonMain`. Keep Compose rendering and Android lifecycle code in
   `:app` initially. Add common unit tests for each extracted game rule.
3. Introduce common interfaces for preferences, game progress storage,
   feedback, and lifecycle/navigation boundaries. Keep Room, SharedPreferences,
   Android sound/haptics, and display refresh-rate handling in Android
   implementations.
4. Add Apple implementations for storage, audio/haptics, and lifecycle, then
   move only UI components supported by the selected Compose Multiplatform
   version into shared UI.
5. Add an iOS application target with adaptive iPhone/iPad navigation and
   verify offline gameplay, persistence, sound, and haptics on iOS simulators
   and devices before claiming platform support.

## Current iOS limitations

No iOS target or Apple platform adapters are configured. The game UI has not
been built or tested with Compose Multiplatform. These changes do not claim iOS
support; a macOS/Xcode environment and incremental validation are still
required. The Hindi resources currently localize the main catalogue, library,
navigation, and settings; individual game instructions and in-game content
remain in English.
