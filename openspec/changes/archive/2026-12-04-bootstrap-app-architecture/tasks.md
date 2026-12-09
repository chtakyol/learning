# Tasks

## 1. Dependencies and toolchain configuration

- [x] 1.1 Add pinned catalog entries to `libs.versions.toml` for Ktor (core, content negotiation, kotlinx-json, logging, mock), Room 3 (`androidx.room3:room3-runtime`, `room3-compiler`), `androidx.sqlite:sqlite-bundled`, DataStore preferences core, Okio, Koin (core, compose, compose-viewmodel, android, test), Navigation Compose, kotlinx-coroutines (core, test), and Turbine. Verify with `./kotlin build` that the catalog parses and every version key resolves.
- [x] 1.2 Enable `settings.kotlin.serialization` and `settings.ktor` in `shared/module.yaml`, list the common dependencies, and add `ktor-client-okhttp` under `dependencies@android` and `ktor-client-darwin` under `dependencies@ios`. Verify `./kotlin build -p android` resolves the graph; the iOS build is deferred because this machine has no Xcode installation.
- [x] 1.3 Configure KSP for Room in `shared/module.yaml` with the compiler processor and `room.schemaLocation` overridden for `@android`, `@iosArm64`, and `@iosSimulatorArm64` (`schemas@<target>`). Verify the Android build emits `schemas@android` without KSP errors; the iOS schema directories are produced when an Xcode environment exists.
- [x] 1.4 Add `koin-android` to `androidApp/module.yaml`. Verify the Android app module still compiles with `./kotlin build -m androidApp`.

## 2. Core contracts and platform seams

- [x] 2.1 Implement the sealed `AppError` categories and `Result` helpers, including cancellation passthrough. Verify with unit tests that each mapped exception kind yields the expected category and that cancellation is rethrown.
- [x] 2.2 Add `DispatcherProvider` (default, IO, main) and the `Logger` `expect`/`actual` for Android and iOS. Verify the dispatcher test asserts the three dispatchers are distinct and replaceable.
- [x] 2.3 Add `AppConfig` and `HttpClientFactory` with JSON negotiation, logging, and timeouts, plus the platform engine `actual`s. Verify with `ktor-client-mock` tests that a valid JSON body decodes, a non-success status maps to the HTTP category with its code, and an exceeded timeout maps to the timeout category.
- [x] 2.4 Add `MetadataEntity`, its DAO, `AppDatabase`, and the `DatabaseFactory` platform implementations (Android database path, iOS documents path, bundled SQLite driver). Verify `./kotlin build -p android` generates the Room implementation and `schemas@android`; the runtime in-memory DAO test lives in `test@ios` because the bundled driver cannot load in host JVM tests (runs in the Xcode follow-up).
- [x] 2.5 Add the `PreferencesStoreFactory` `expect`/`actual` and `PreferencesRepository` with one documented default key. Verify a unit test with a fake data source observes the default before any write and the written value afterwards.

## 3. Dependency graph and app shell

- [x] 3.1 Assemble the Koin modules (core, database, preferences, network, platform) and the idempotent `initKoin(AppConfig)`. Verify with a Koin application test that the shared graph resolves its key components and that a second `initKoin` call is a no-op; database-backed definitions are covered by the iOS DAO test because Room cannot open on the host JVM.
- [x] 3.2 Wire startup: Android `MainActivity` calls `initKoin` with `androidContext` before `setContent`; iOS `ViewController()` calls `initKoin` before creating the Compose controller. Verify the app launches on the Android emulator without a graph error; iOS sources are written but compile only once Xcode is installed.
- [x] 3.3 Replace `App()` with the Material 3 theme (light/dark from system appearance) and a `NavHost` whose only route is a `Home` placeholder screen. Verify previews render and the Android launch shows Home in light and dark; iOS is not compiled because Xcode is unavailable.
- [x] 3.4 Delete the template demo (`Greeting.kt`, `Platform.kt`, both platform actuals, and the three platform tests). Verify no demo symbol remains referenced (`grep` for `getPlatform`/`Greeting`) and `./kotlin test -p android` passes.
- [x] 3.5 Document the package layout, startup flow, and run commands in `../../../../README`. Verify each documented command (`./kotlin build -p android`, `./kotlin test -p android`, `./kotlin run -m androidApp`) executes as written; `./kotlin run -m androidApp` is confirmed in task 4.3.

## 4. Integration verification

- [x] 4.1 Run `./kotlin build -p android` for the project and confirm the Android targets compile with the new dependencies; iOS compilation is deferred with the Xcode setup.
- [x] 4.2 Run `./kotlin test -p android` and confirm the new core, transport, preference, and DI tests pass (14/14 passing); the iOS-only DAO test runs in the follow-up.
- [x] 4.3 Launch the Android app, confirm Home renders in light and dark appearance, and confirm no template greeting appears. iOS runtime launch is deferred to the follow-up change.

## Workflow follow-up

- Review the change with `openspec validate bootstrap-app-architecture --strict`.
- Archive the change after implementation and verification are complete.
- In a separate follow-up change owned by the user, launch the iOS simulator app and verify startup, appearance switching, and the database/preference drivers that this change only compiles.
