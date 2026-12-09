# topics Specification

## Purpose

Keeps the topic catalogue synchronized from the server, stores it locally, and presents it as the app's first screen with cached data available offline.

## Requirements

### Requirement: Catalogue synchronization on launch

The app SHALL request the topic catalogue from `GET topics` when the Topics screen starts and SHALL store every successful response.

#### Scenario: Successful launch fetch

- **WHEN** the app starts and the server returns a topic list
- **THEN** the returned topics are stored locally

#### Scenario: Retry after failure

- **WHEN** a launch refresh fails and the user triggers retry
- **THEN** the app requests the catalogue again

### Requirement: Cached catalogue rendering

The app SHALL render the locally stored catalogue immediately on launch, before a refresh completes, and SHALL keep it visible when a refresh fails.

#### Scenario: Cache shown before refresh finishes

- **WHEN** stored topics exist and the app starts
- **THEN** those topics are visible without waiting for the network response

#### Scenario: Refresh failure with cache

- **WHEN** a refresh fails while stored topics exist
- **THEN** the stored topics remain visible and the failure is surfaced without blocking the screen

### Requirement: Snapshot replacement and order

The app SHALL replace the stored catalogue with each successful response, preserve the server's ordering, and remove topics the response no longer contains.

#### Scenario: Topic removed upstream

- **WHEN** a successful response omits a topic that was stored previously
- **THEN** that topic no longer appears in the app

#### Scenario: Server order preserved

- **WHEN** a successful response lists topics in a specific order
- **THEN** the app displays topic cards in that same order

### Requirement: Topics summary

The Topics screen SHALL show the title "Topics", the number of topics in the catalogue, and the total number of questions across all topics.

#### Scenario: Counts derive from the catalogue

- **WHEN** the stored catalogue contains several topics with coverage totals
- **THEN** the header shows the topic count and the sum of all coverage totals

### Requirement: Topic card content

Each topic card SHALL show the topic title, mastery, studied progress, and last-studied information, using a placeholder for unknown values.

#### Scenario: Mastery present

- **WHEN** a topic reports mastery `0.76`
- **THEN** the card shows `76%` and a mastery indicator at that proportion

#### Scenario: Mastery unknown

- **WHEN** a topic reports `mastery` as null
- **THEN** the card shows a placeholder instead of a percentage and no mastery fill

#### Scenario: Never studied

- **WHEN** a topic reports `lastStudiedAt` as null
- **THEN** the card states that the topic has not been studied yet

#### Scenario: Coverage progress

- **WHEN** a topic reports `completed` out of `total` questions
- **THEN** the card shows the completed/total label and a coverage indicator proportional to the reported ratio

### Requirement: Screen states

The Topics screen SHALL distinguish first load, empty, and failure-without-cache states, and SHALL offer retry only when no cached content can be shown.

#### Scenario: First load without cache

- **WHEN** the app starts with no stored topics and a refresh is in flight
- **THEN** the screen shows a loading state

#### Scenario: Empty catalogue

- **WHEN** a successful response contains no topics
- **THEN** the screen shows an empty state

#### Scenario: Failure without cache

- **WHEN** the launch refresh fails and no topics are stored
- **THEN** the screen shows an error state with a retry action

### Requirement: Topic card selection

The Topics screen SHALL make each topic card selectable and open the detail destination for that topic's identifier.

#### Scenario: Selecting a topic

- **WHEN** the user taps a topic card
- **THEN** the app opens the detail destination for that topic's identifier

#### Scenario: Returning to the catalogue

- **WHEN** the user navigates back from the detail destination
- **THEN** the Topics screen is shown again with its existing content
