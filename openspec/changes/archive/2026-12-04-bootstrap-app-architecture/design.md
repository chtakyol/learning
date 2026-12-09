# Design

## Context

See `proposal.md` for motivation. Constraints that shape the approach:

- The project builds with the Kotlin Toolchain 0.14.1 (`module.yaml` + `project.yaml`, `./kotlin` wrapper), not Gradle. Dependencies come from `libs.versions.toml` via `$libs.*` and from toolchain catalogs (`$compose.*`, `$kotlin.*`).
- Targets are `android`, `iosArm64`, and `iosSimulatorArm64`; there is no JVM desktop target.
- This machine has no Xcode installation, so iOS cannot be compiled or run here. iOS sources are still written so the targets compile once Xcode is installed; all build and test verification in this change is Android-only.
- The only existing code is the Compose template (`App.kt`, `Greeting.kt`, `Platform.kt` and platform actuals) plus the platform entry points.
- There is no `BuildConfig` equivalent; runtime configuration must be passed explicitly.
- No existing specs; this change creates `app-shell` and `data-foundation`.

## Goals / Non-Goals

**Goals:**

- Make every chosen library resolve and compile on Android before any feature code exists, with iOS sources kept structurally aligned for the follow-up.
- Establish layering boundaries (presentation → domain → data) with one shared failure contract.
- Keep platform-specific code confined to `src@android` and `src@ios`.

**Non-Goals:**

- Any real endpoint, repository, use case, or screen beyond the Home placeholder.
- Module splitting; build-time optimization; CI.
- Choosing an API contract or auth scheme.
- iOS runtime validation: the iOS targets must keep compiling, but simulator launch, appearance checks, and iOS build/release pipeline work belong to a follow-up change owned by the user.

## Decisions

### 1. One `shared` module, package-based layering

Keep `androidApp`, `iosApp`, `shared` as-is and organize `shared/src` by responsibility:

```
core/{result,network,database,datastore,dispatchers,logging}
di/
navigation/
ui/theme/
feature/            (empty until the first feature change)
```

**Why:** the Toolchain is at 0.14.x and every extra module adds `module.yaml` surface and IDE sync cost. Package boundaries are cheap to enforce now and can become modules later without touching call sites.

**Alternative:** `core:*` and `feature:*` Toolchain modules now — rejected for bootstrap because it multiplies configuration before any behavior exists.

### 2. Koin started explicitly from platform entry points

`initKoin(extra: KoinAppDeclaration?)` lives in `shared`; Android calls it from `MainActivity.onCreate` with `androidContext`, iOS calls it from `ViewController()`. Initialization is guarded so a second call is a no-op (`GlobalContext.getOrNull() == null` check).

**Why:** symmetric on both platforms, no Compose lifecycle dependency, and the graph exists before `setContent`/`ComposeUIViewController`. The iOS call is included for compile symmetry; its runtime behavior is verified in a follow-up change.

**Alternative:** `KoinApplication { }` composable — rejected because it ties graph lifetime to composition and makes iOS startup ordering less explicit.

**Alternative:** `koinViewModel()` requires Koin's Compose integration; retained, but only inside screens.

### 3. `kotlin.Result` + sealed `AppError`

Shared operations return `Result<T>` whose failure contains a sealed `AppError` (`Network`, `Timeout`, `Http(code)`, `Serialization`, `Storage`, `Unknown(cause)`). A `runCatchingApp` helper maps Ktor, serialization, and platform exceptions into those categories and rethrows cancellation.

**Why:** the user chose the built-in type; it keeps the dependency surface small. Mapping rules are a single place to test.

**Alternative:** `kotlin-result` library — rejected by decision, though its typed `Result<V, E>` would avoid the wrapper.

**Trade-off to contain:** the Kotlin team discourages `Result` in public API because its semantics may evolve. Keep it internal to `shared`; ViewModels translate to `UiState`, and public platform-facing APIs never expose it.

### 4. Room 3 with the bundled SQLite driver

Use `androidx.room3:room3-runtime` + `room3-compiler` (KSP) + `androidx.sqlite:sqlite-bundled`, with `BundledSQLiteDriver` and an absolute database path chosen per platform (Android `Context.getDatabasePath`, iOS `NSDocumentDirectory`). One infrastructure entity (`MetadataEntity`) and one DAO prove generation works. Schema export uses per-target directories: `schemas@android`, `schemas@iosArm64`, `schemas@iosSimulatorArm64`.

**Why:** Room 3 is the current KMP line and the bundled SQLite build removes per-platform driver divergence. Per-target schema locations are a documented Toolchain limitation (KTC-6081); concurrent KSP runs would otherwise corrupt the JSON.

**Alternatives:** Room 2.8 with `AndroidSQLiteDriver`/`NativeSQLiteDriver` — viable fallback if Room 3/KSP fails; SQLDelight — different query model and codegen, rejected unless Room proves unusable.

### 5. DataStore preferences over Okio paths

`datastore-preferences-core` with `PreferenceDataStoreFactory` and an Okio `Path` produced per platform. A `PreferencesRepository` exposes typed `Flow`s with documented defaults.

**Why:** official JetBrains/AndroidX multiplatform support; no extra abstraction library.

**Alternatives:** `multiplatform-settings` (simpler but less flow-oriented), raw `NSUserDefaults`/`SharedPreferences` (duplicated per platform).

### 6. Type-safe Navigation Compose routes

`org.jetbrains.androidx.navigation:navigation-compose` with `@Serializable` route objects; the only route now is `Home`. Serialization is enabled through `settings.kotlin.serialization: enabled` + `$kotlin.serialization.json`.

**Why:** matches the chosen stack; adding arguments later does not require string parsing.

### 7. Platform seams as `expect`/`actual` factories

`DatabaseFactory`, `DataStoreFactory`, `HttpClientEngine`, `Logger`, and `DispatcherProvider` are interfaces/expect declarations implemented in `src@android` and `src@ios`. DI modules bind the actuals at startup.

**Why:** keeps `commonMain` free of platform types and gives tests injectable seams. `DispatcherProvider` in particular makes ViewModel tests deterministic.

### 8. Configuration via `initKoin`, not BuildConfig

A data class (`AppConfig`) carries the base URL and timeout, defaulted in `initKoin` and overridable by platform entry points. No secrets are committed; the placeholder URL is inert because no request is made in this change.

**Why:** the Toolchain has no build-config codegen; explicit injection is testable and avoids `expect` constants.

### 9. Testing scope

`kotlin-test` + `kotlinx-coroutines-test` for pure logic, `ktor-client-mock` for transport mapping, Turbine for flows, `koin-test` for graph verification. Database tests use an in-memory driver where the target allows. Instrumented UI tests are out of scope.

## Risks / Trade-offs

- **KSP + Room on Kotlin Toolchain 0.14.x is immature** (KTC-5602, KTC-6081) → per-target schema directories, a minimal single entity first, and a stated fallback to Room 2.8 or SQLDelight behind the same factory boundary. Do not proceed to feature work until `./kotlin build` and `./kotlin test` pass on all targets.
- **Room 3 coordinates/APIs are new** → verify `androidx.room3:room3-runtime` and the `Room.databaseBuilder`/`setDriver` surface during the catalog task; pin exact versions rather than relying on transitive resolution.
- **`kotlin.Result` as a public return type is discouraged upstream** → contain it inside `shared`; if it becomes painful, introduce an `AppResult` wrapper without spec changes.
- **Koin double initialization on iOS** (entry point re-entry, hot reload) → idempotent check before `startKoin`; verify by relaunching the simulator app.
- **DataStore `createWithPath` API differs across versions** → confirm against the pinned version; fallback is `PreferenceDataStoreFactory.create` with a `File` on Android and a path-backed file on iOS.
- **Native binary size grows with Ktor/Darwin and bundled SQLite** → accepted for bootstrap; revisit only if app size becomes a constraint.
- **Two source sets (`src@ios`) share one schema configuration** → schema options are set separately for `iosArm64` and `iosSimulatorArm64` even though they build the same code.
- **iOS is compiled but never run in this change** → treat iOS startup, appearance switching, drivers, and Xcode integration as unverified. Do not call the bootstrap complete for iOS; the follow-up change must launch the simulator app and re-check the `app-shell` and `data-foundation` scenarios on that platform.
- **Xcode is not installed on this machine** → no iOS compile is possible right now, not even a type check. Keep iOS sources aligned by review and by mirroring the Android implementation, and treat `./kotlin build -p android` as the gate. The follow-up change must install/select Xcode, run `./kotlin build` without `-p`, and fix any compile differences.

## Migration Plan

1. Merge build configuration and core wiring in one change; the app remains launchable at every step (placeholder Home screen).
2. Remove demo types and their tests in the same change so no dead references remain.
3. No persisted data exists, so no data migration is required. Schema files start empty.
4. Rollback is reverting the change commit(s); no external state to undo.
5. iOS follow-up starts from a green compile: restore any deliberate build exclusions first, then launch the simulator app and verify startup, theme switching, and the database/preference drivers.

## Open Questions

None that affect specs or task breakdown. Exact dependency versions are resolved during the catalog task from the current stable releases.
