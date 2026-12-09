# Proposal

## Why

The app's base URL is currently a placeholder baked into source (`AppConfig` defaults to `https://example.invalid/`), and the Kotlin Toolchain does not generate an Android-style `BuildConfig` (KTC-842). Every environment switch would otherwise require editing and recompiling source, and inlining hosts in entry points couples builds to one machine.

## What Changes

- Add a local Kotlin Toolchain plugin module `build-config` (`jvm/amper-plugin`) that reads build-time properties and generates Kotlin sources.
- Register the plugin in `project.yaml` and enable it on the `shared` module; the generated sources join `shared`'s compilation so both platform apps can read them.
- Read `base.url.android` and `base.url.ios` from the project-root `local.properties`, falling back to development defaults when the file or keys are missing.
- Generate `com.cihatakyol.learning.generated.BuildConfig` with `ANDROID_BASE_URL` and `IOS_BASE_URL` constants.
- Pass the generated constant into `initKoin(AppConfig(baseUrl = …))` from `MainActivity` and `ViewController`.
- Add `local.properties` to `.gitignore` and commit `local.properties.example` documenting the keys.
- Add plugin unit tests for custom values, missing file, missing keys, and escaping.
- No feature, network, or UI behavior is added; the topics work builds on this.

## Capabilities

### New Capabilities

- `build-configuration`: how the build turns project properties into platform base URLs and how the app starts with them.

### Modified Capabilities

- None.

## Impact

- New module: `build-config/` (module.yaml, plugin.yaml, task source, tests).
- Build configuration: `project.yaml`, `shared/module.yaml`.
- Entry points: `androidApp/src/MainActivity.kt`, `iosApp/src/ViewController.kt`.
- Repository hygiene: `.gitignore`, new `local.properties.example`.
- Generated output: `BuildConfig.kt` under the module build directory, compiled into `shared`.
- No new external runtime dependencies.
