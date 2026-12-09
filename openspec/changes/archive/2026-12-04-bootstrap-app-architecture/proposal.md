# Proposal

## Why

The repository is still the unmodified Kotlin Multiplatform template: it renders a platform greeting and has no dependency, storage, error, or navigation foundation. Every future feature would otherwise re-decide where code lives and whether the chosen stack actually builds on Android and iOS. Establishing one verified structure now prevents divergent ad-hoc wiring later.

## What Changes

- Add catalog entries and toolchain settings for Ktor, Room 3 (KSP), DataStore, Okio, Koin, Navigation Compose, coroutines, and test libraries.
- Enable kotlinx.serialization and Ktor in the shared module, and configure KSP Room processors with per-target schema locations.
- Introduce a package skeleton under `shared/src`: `core` (result, network, database, datastore, dispatchers, logging), `di`, `navigation`, `ui/theme`, and `feature`.
- Implement minimal wiring:
  - `AppResult`/`AppError` failure contract on top of `kotlin.Result`
  - `HttpClientFactory` with platform HTTP engines
  - `AppDatabase` plus platform driver factories, with one entity so code generation is exercised
  - DataStore factory plus a `PreferencesRepository` with one key
  - `DispatcherProvider` and `Logger`
  - Koin modules and `initKoin()` invoked from the Android and iOS entry points (iOS sources are written but not compiled or verified in this change because Xcode is unavailable here)
- Replace the greeting demo with a Material3 theme and a `NavHost` containing a single `Home` placeholder route.
- Add tests for platform-independent pieces: error mapping, preference defaults, and dispatcher contracts.
- **BREAKING**: removes the `Greeting`/`Platform` demo types and their platform tests, and the demo UI in `App()`.
- Out of scope: real API calls, repositories, use cases, feature screens, authentication, pagination, CI, release configuration, and all iOS build/runtime verification (there is no Xcode installation on this machine). iOS sources are prepared for the follow-up but are not compiled here.

## Capabilities

### New Capabilities

- `app-shell`: how the app starts on each platform, composes its dependency graph, applies its theme, and hosts navigation.
- `data-foundation`: how the app builds HTTP transport, persists locally through a database and preferences, and reports failures through the shared `Result` contract.

### Modified Capabilities

- None; the project has no existing specs.

## Impact

- Build configuration: `libs.versions.toml`, `shared/module.yaml`, `androidApp/module.yaml`.
- Shared code: `shared/src/**`, `shared/src@android/**`, `shared/src@ios/**`, plus test sources.
- Platform entry points: `androidApp/src/MainActivity.kt`, `iosApp/src/ViewController.kt`. Android is launched and verified; the iOS entry point and drivers are written but not compiled here.
- Removed demo code: `shared/src/Greeting.kt`, `shared/src/Platform.kt`, `shared/src@android/Platform.android.kt`, `shared/src@ios/Platform.ios.kt`, `shared/test/PlatformTest.kt`, `shared/test@android/PlatformAndroidTest.kt`, `shared/test@ios/PlatformIosTest.kt`.
- New external dependencies: Ktor, Room 3, androidx.sqlite bundled driver, DataStore, Okio, Koin, Navigation Compose, kotlinx-coroutines-test, Turbine, ktor-client-mock, koin-test.
