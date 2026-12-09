# topic-detail Specification

## Purpose

Defines how the app loads one topic's module and lesson tree from the server and presents its progress, hierarchy, and failure states.

## Requirements

### Requirement: Topic detail loading

When the detail screen opens for a topic, the app SHALL request `GET /topics/{id}` with the identifier supplied by navigation and SHALL show a loading state until the request settles.

#### Scenario: Successful load

- **WHEN** the detail screen opens for an existing topic and the server returns the detail payload
- **THEN** the screen shows that topic's title, description, summary, modules, and lessons

#### Scenario: Loading state

- **WHEN** the detail request is in flight
- **THEN** the screen shows a loading state instead of empty content

#### Scenario: Selected topic identifier

- **WHEN** navigation opens the detail screen for a topic identifier
- **THEN** the request uses that same identifier

### Requirement: Topic summary

The detail screen SHALL show the topic title, description, mastery, coverage, and last-studied information, using placeholders for unknown values.

#### Scenario: Mastery present

- **WHEN** the topic reports mastery `0.76`
- **THEN** the screen shows `76%` and a mastery indicator at that proportion

#### Scenario: Mastery unknown

- **WHEN** the topic reports mastery as null
- **THEN** the screen shows a placeholder instead of a percentage and no mastery fill

#### Scenario: Coverage progress

- **WHEN** the topic reports coverage `completed = 3`, `total = 6`, and `ratio = 0.5`
- **THEN** the screen shows `3/6` studied and a coverage indicator at `0.5`

#### Scenario: Last studied unknown

- **WHEN** the topic reports `lastStudiedAt` as null
- **THEN** the screen states that the topic has not been studied yet

#### Scenario: Description present

- **WHEN** the topic returns a description
- **THEN** the screen shows it below the topic title

### Requirement: Module and lesson hierarchy

The detail screen SHALL render modules and their lessons in the order returned by the server, and each module SHALL show its title, lesson completion counts, and mastery when available.

#### Scenario: Server order preserved

- **WHEN** the response lists modules and lessons in a specific order
- **THEN** the screen renders them in that same order

#### Scenario: Module progress

- **WHEN** a module reports three lessons and one completed
- **THEN** the module header shows `1/3` and, when mastery is present, its percentage

#### Scenario: Lessons listed under their module

- **WHEN** a module contains lessons
- **THEN** each lesson appears under that module with its title and status

### Requirement: Lesson status

The detail screen SHALL show a distinct status for each lesson covering not started, studied, quizzed, and unresolved mistakes, and SHALL treat an unrecognized status as not started instead of failing the screen.

#### Scenario: Known statuses

- **WHEN** a lesson reports not started, studied, quizzed, or unresolved mistakes
- **THEN** its row shows the matching status label and indicator

#### Scenario: Unknown status

- **WHEN** a lesson reports a status the app does not recognize
- **THEN** the screen still renders the lesson and treats it as not started

### Requirement: Collapsible modules

The detail screen SHALL present modules as collapsible sections that are expanded when content first appears, and toggling a module SHALL show or hide its lessons without requesting the topic again.

#### Scenario: Expanded by default

- **WHEN** topic content first appears
- **THEN** every module is expanded and its lessons are visible

#### Scenario: Toggle a module

- **WHEN** the user activates a module header
- **THEN** that module's lessons collapse or expand and no network request is made

### Requirement: Failure states and retry

The detail screen SHALL show a recoverable error with retry when the request fails for a transient reason, and SHALL show a not-found state with a back action when the server reports that the topic does not exist.

#### Scenario: Transient failure

- **WHEN** the request fails because of a network, timeout, server, or response-decoding failure
- **THEN** the screen shows an error message and a retry action

#### Scenario: Retry succeeds

- **WHEN** the user retries after a transient failure and the server returns the topic
- **THEN** the content replaces the error state

#### Scenario: Topic not found

- **WHEN** the server reports that the topic does not exist
- **THEN** the screen shows a not-found message and a back action

### Requirement: Accessible progress

Progress and lesson status SHALL be conveyed by text as well as bars or icons, and the topic summary and lesson rows SHALL expose combined accessibility descriptions.

#### Scenario: Screen reader summary

- **WHEN** a screen reader focuses the topic summary
- **THEN** it reads the mastery, coverage, and last-studied information together

#### Scenario: Status is not color-only

- **WHEN** a lesson row is presented
- **THEN** its status is available as text, not only as an icon or color

### Requirement: Lesson selection

The detail screen SHALL make each lesson row selectable and open the lesson destination for that lesson's identifier.

#### Scenario: Selecting a lesson

- **WHEN** the user taps a lesson row
- **THEN** the app opens the lesson destination for that lesson's identifier

#### Scenario: Returning to topic detail

- **WHEN** the user navigates back from the lesson destination
- **THEN** the topic detail screen is shown again with its content and module expansion state preserved
