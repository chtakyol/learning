# Tasks

## 1. Build-config plugin

- [x] 1.1 Create `build-config/module.yaml` with `product: jvm/amper-plugin`, a `plugin.yaml` declaring the `generate` task and `generated.sources` for Kotlin, and register the module in `project.yaml` under `plugins:`. Verify `./kotlin show modules` lists `build-config`.
- [x] 1.2 Implement the `@TaskAction` that reads `base.url.android` and `base.url.ios` from `${module.rootDir}/../local.properties`, applies the dev defaults when absent, escapes values, and writes `com.cihatakyol.learning.generated.BuildConfig`. Enable `build-config` on `shared`. Verify `./kotlin build -p android` succeeds with no `local.properties` and produces the file with `http://10.0.2.2:3000/` and `http://localhost:3000/`.
- [x] 1.3 Add plugin tests covering custom values, missing file, one missing key, unknown keys (`sdk.dir`), and quote/backslash escaping. Verify `./kotlin test -m build-config` passes.
- [x] 1.4 Add `local.properties` to `.gitignore` and commit `local.properties.example` documenting both keys. Verify a custom value in `local.properties` regenerates the constant and removing it restores the defaults.

## 2. Startup wiring

- [x] 2.1 Pass `AppConfig(baseUrl = BuildConfig.ANDROID_BASE_URL)` from `MainActivity` and add a shared test asserting both generated constants are non-blank absolute `http(s)` URLs. Verify `./kotlin test -p android` passes.
- [x] 2.2 Pass `AppConfig(baseUrl = BuildConfig.IOS_BASE_URL)` from `ViewController`. Verify by inspection; iOS compilation stays deferred until Xcode is installed.
- [x] 2.3 Document the new configuration in `../../../../README`: keys, defaults, where the generated file lives, and the no-Xcode platform flag. Verify the documented commands (`./kotlin build -p android`, `./kotlin test -p android`) still run as written.

## 3. Integration verification

- [x] 3.1 Run `./kotlin build -p android` and confirm the generated `BuildConfig.kt` content matches the documented defaults.
- [x] 3.2 Launch the Android app on the emulator and confirm startup completes without a dependency-graph error; no network call is expected in this change.

## Workflow follow-up

- Review with `openspec validate add-build-config-plugin --strict`.
- Archive after implementation and verification.
- The iOS entry point and its generated constant are compiled and verified in the Xcode follow-up.
