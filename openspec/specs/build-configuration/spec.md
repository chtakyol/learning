# build-configuration Specification

## Purpose

Defines how build-time project properties become platform base URLs that the app's dependency graph uses at startup.

## Requirements

### Requirement: Generated build configuration

The build SHALL generate a Kotlin `BuildConfig` object containing `ANDROID_BASE_URL` and `IOS_BASE_URL` constants before compiling the shared module, sourcing the values from the project properties file.

#### Scenario: Custom URLs are generated

- **WHEN** the properties file defines `base.url.android=http://192.168.1.10:3000/` and `base.url.ios=http://localhost:3001/`
- **THEN** the generated `BuildConfig` contains those exact values

#### Scenario: Generated constants are compiled

- **WHEN** the project builds after generation
- **THEN** shared and platform code can reference the generated constants without additional configuration

### Requirement: Development defaults

The build SHALL succeed when the properties file or individual keys are absent, using documented development defaults for the missing values.

#### Scenario: Properties file missing

- **WHEN** no `local.properties` file exists at the project root
- **THEN** the build succeeds with the Android default `http://10.0.2.2:3000/` and the iOS default `http://localhost:3000/`

#### Scenario: Single key missing

- **WHEN** the properties file exists but omits `base.url.ios`
- **THEN** the generated Android URL uses the provided value and the iOS URL uses its default

### Requirement: Unrelated properties are ignored

The build SHALL ignore property keys it does not own, including machine-local Android SDK settings, so the same file can hold other tool configuration.

#### Scenario: SDK path present

- **WHEN** the properties file contains `sdk.dir` alongside the base URL keys
- **THEN** generation succeeds and the SDK value does not appear in the generated source

### Requirement: Platform startup uses configured URL

The Android and iOS entry points SHALL start the shared dependency graph with their platform's generated base URL.

#### Scenario: Android startup

- **WHEN** the Android app initializes its dependency graph
- **THEN** the configured HTTP client resolves relative requests against `BuildConfig.ANDROID_BASE_URL`

#### Scenario: iOS startup

- **WHEN** the iOS app initializes its dependency graph
- **THEN** the configured HTTP client resolves relative requests against `BuildConfig.IOS_BASE_URL`
