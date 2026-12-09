# Design

## Context

See `proposal.md` for motivation. Relevant constraints:

- The project uses the Kotlin Toolchain 0.14.1; there is no AGP and therefore no generated `BuildConfig` (tracked upstream as KTC-842).
- The Toolchain supports local plugins: a module with `product: jvm/amper-plugin`, a `plugin.yaml` declaring tasks, and `generated.sources` entries that join a module's compilation.
- `shared` is consumed by both apps, so generating the constants there makes them visible to both entry points.
- This machine has no Xcode, so iOS remains compile-unverified.

## Goals / Non-Goals

**Goals:**

- A single, reviewable source of truth for base URLs, outside feature code.
- Build-time generation with sane dev defaults so fresh clones build without setup.
- Per-platform values, because the Android emulator reaches the host at `10.0.2.2` while the iOS simulator uses `localhost`.

**Non-Goals:**

- Release signing, flavors, or a full environment matrix.
- Secrets management; these are non-secret development hosts.
- Changing networking or UI behavior beyond where the base URL comes from.

## Decisions

### 1. Local Toolchain plugin instead of app constants

Create `build-config/` (`jvm/amper-plugin`) with a `generate` task that writes `BuildConfig.kt`. Register it in `project.yaml` and enable it on `shared`.

**Why:** it is the documented workaround JetBrains uses internally, keeps URLs out of source, and regenerates on property changes. It also gives future features a place to add build-time values.

**Alternatives:** AGP `buildConfigField` — unavailable in this toolchain. A constant in `androidApp`/`iosApp` — simplest, but not build-time configuration and duplicates the value. Compose resources — couples configuration to UI and still requires a source edit per environment.

### 2. Properties live in a gitignored root `local.properties`

Read `base.url.android` and `base.url.ios` from the project root. Commit `local.properties.example`; add `local.properties` to `.gitignore`. Unknown keys (`sdk.dir`, signing data) are ignored.

**Why:** standard Android-adjacent location, no secrets in Git, and one file per machine. The plugin only interprets the keys it owns.

**Alternative:** a committed `build.properties` overridden by `local.properties` — more machinery than needed now; revisit when a second environment (staging) actually exists.

### 3. Generate both platform constants, choose at the entry point

The generated object is:

```kotlin
package com.cihatakyol.learning.generated

public object BuildConfig {
    public const val ANDROID_BASE_URL: String = "http://10.0.2.2:3000/"
    public const val IOS_BASE_URL: String = "http://localhost:3000/"
}
```

`MainActivity` passes `AppConfig(baseUrl = BuildConfig.ANDROID_BASE_URL)` and `ViewController` passes `IOS_BASE_URL`.

**Why:** a single generated value cannot be right for both hosts; entry points already own platform wiring, so selection belongs there. `AppConfig` keeps its placeholder default for unit tests and library consumers.

### 4. Tolerant generation with documented defaults

If the file or a key is missing, the task writes the development defaults rather than failing. Values are escaped for Kotlin string literals.

**Why:** a fresh clone or CI without `local.properties` must build. Failing the build would make the plugin a setup prerequisite before the first compile.

**Trade-off:** a release build can silently use dev defaults. Recorded as a risk; production CI should assert the keys exist before packaging.

### 5. Test the task action as plain Kotlin

The plugin's `@TaskAction` is a top-level function taking `Path`s, so unit tests call it with temporary directories and assert the generated file contents. No Gradle or toolchain instrumentation is needed.

**Why:** fast, deterministic verification of parsing, defaults, and escaping; the toolchain-level check remains `./kotlin build -p android` plus inspecting the generated file.

## Risks / Trade-offs

- **`jvm/amper-plugin` is an early API** → pin the wrapper to 0.14.1 (already pinned) and keep the plugin tiny; if the API changes, the task body moves with minimal rewriting.
- **Release builds may silently fall back to dev URLs** → document the keys in `local.properties.example` and add a CI assertion before packaging; not solved in this change.
- **`local.properties` is also used by Android tooling** → the parser reads only `base.url.*` keys and `java.util.Properties` handles escaped Windows paths, so `sdk.dir` is untouched.
- **Generated sources are common code** → both constants are available on both platforms; only the entry point chooses. This is intentional and does not add per-platform source sets.
- **iOS remains uncompiled** → the iOS constant and call site are written but validated only when Xcode is installed.

## Migration Plan

1. Add the plugin and generated source; existing `AppConfig` default remains as a fallback, so no call site breaks mid-change.
2. Switch both entry points to the generated constants in the same change.
3. No persisted data or schema changes. Rollback is deleting the plugin module, its `project.yaml`/`module.yaml` entries, and reverting the two entry points.

## Open Questions

None that affect specs or tasks.
