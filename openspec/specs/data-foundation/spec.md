# data-foundation Specification

## Purpose

Defines the shared transport, local persistence, preferences storage, and failure-reporting contract that feature code builds on.

## Requirements

### Requirement: Shared HTTP transport

The app SHALL provide one shared HTTP client that encodes and decodes JSON, applies a bounded request timeout, and runs on the native networking stack of each target platform.

#### Scenario: JSON response decoding

- **WHEN** a request receives a JSON body matching the requested serializable type
- **THEN** the body is decoded into that type

#### Scenario: Configurable base URL

- **WHEN** the app starts with a base URL configured
- **THEN** requests using relative paths are resolved against that base URL

#### Scenario: Request exceeds timeout

- **WHEN** a request runs longer than the configured timeout
- **THEN** the operation fails with a timeout category instead of hanging

#### Scenario: Platform networking

- **WHEN** the client is created on Android or on iOS
- **THEN** it uses a networking engine available on that platform

### Requirement: Local database

The app SHALL persist entities in a local SQLite database created in a platform-appropriate application directory, and SHALL verify its schema generation during the build of every supported target.

#### Scenario: First database access

- **WHEN** the app accesses the database for the first time on a device
- **THEN** the database file and its declared tables are created without error

#### Scenario: Data survives restart

- **WHEN** an entity is written and the app process is restarted
- **THEN** the entity can be read back

#### Scenario: Schema verification per target

- **WHEN** the project is built for Android, iOS device, or iOS simulator
- **THEN** schema generation succeeds and a schema file is produced for that target

### Requirement: Preferences storage

The app SHALL persist simple preference values across launches and SHALL expose them as observable streams that emit the current value on collection.

#### Scenario: Default before first write

- **WHEN** a preference key has never been written
- **THEN** observing it emits the documented default value

#### Scenario: Persisted across launches

- **WHEN** a preference value is written and the app is relaunched
- **THEN** observing the key emits the written value

#### Scenario: Update propagation

- **WHEN** a preference value changes while an observer is active
- **THEN** the observer receives the new value without re-subscribing

### Requirement: Failure reporting contract

Shared operations SHALL return failures as `kotlin.Result` values carrying one of a closed set of error categories (network, timeout, HTTP status, serialization, storage, unknown) instead of throwing across layer boundaries, and MUST preserve the original cause when an unexpected exception is mapped.

#### Scenario: Successful operation

- **WHEN** an operation completes normally
- **THEN** it returns a successful result containing the value

#### Scenario: Non-success HTTP status

- **WHEN** a response carries a non-success HTTP status
- **THEN** the operation returns a failed result with the HTTP status category and the status code

#### Scenario: Malformed payload

- **WHEN** a response body cannot be decoded into the requested type
- **THEN** the operation returns a failed result with the serialization category

#### Scenario: Unexpected exception

- **WHEN** an operation throws an exception that does not map to another category
- **THEN** the operation returns a failed result with the unknown category and retains the original cause
