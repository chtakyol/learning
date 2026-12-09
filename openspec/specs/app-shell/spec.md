# app-shell Specification

## Purpose

Defines how the app starts on Android and iOS, composes its shared dependencies, presents its visual theme, and hosts navigation between screens.

## Requirements

### Requirement: Single dependency graph initialization

The app MUST initialize its shared dependency graph exactly once per process, before the first screen is composed, and MUST fail visibly if initialization throws instead of continuing with a partially built graph.

#### Scenario: Cold start on Android

- **WHEN** the Android process starts and the main activity is created
- **THEN** the shared dependency graph is initialized before any screen content is composed

#### Scenario: Cold start on iOS

- **WHEN** the iOS app creates its root view controller
- **THEN** the shared dependency graph is initialized before the first Compose content is rendered

#### Scenario: Initialization failure

- **WHEN** dependency graph initialization throws during startup
- **THEN** the app stops the startup path and surfaces the failure instead of rendering screens with unresolved dependencies

### Requirement: Shared theme

The app SHALL render every screen inside one Material 3 theme, and SHALL select a light or dark color scheme from the device appearance setting without requiring a restart.

#### Scenario: Device in light appearance

- **WHEN** the device reports a light appearance at startup
- **THEN** all screens use the light color scheme

#### Scenario: Device in dark appearance

- **WHEN** the device reports a dark appearance at startup
- **THEN** all screens use the dark color scheme

#### Scenario: Appearance changes while running

- **WHEN** the device switches between light and dark appearance while the app is running
- **THEN** the active screen updates to the matching color scheme

### Requirement: Navigation shell

The app SHALL present a navigation host as its root content whose start destination is a Topics screen, and every destination SHALL be addressable by a stable route.

#### Scenario: Launch destination

- **WHEN** the app finishes startup
- **THEN** the Topics screen is the visible content

#### Scenario: Route resolution

- **WHEN** navigation is asked to open a declared destination
- **THEN** the matching screen becomes visible and the previous destination remains on the back stack

### Requirement: No template demo content

The app SHALL NOT render the template greeting, platform name, or click-counter content in any build.

#### Scenario: Template demo removed

- **WHEN** the app launches after this change
- **THEN** no greeting text, platform label, or toggle button from the template is shown

#### Scenario: Demo sources removed

- **WHEN** the shared sources are compiled
- **THEN** no greeting or platform demo type remains referenced by production or test sources
