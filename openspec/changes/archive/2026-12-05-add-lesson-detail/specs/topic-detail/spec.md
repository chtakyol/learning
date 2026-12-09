# Spec Delta

## ADDED Requirements

### Requirement: Lesson selection

The detail screen SHALL make each lesson row selectable and open the lesson destination for that lesson's identifier.

#### Scenario: Selecting a lesson

- **WHEN** the user taps a lesson row
- **THEN** the app opens the lesson destination for that lesson's identifier

#### Scenario: Returning to topic detail

- **WHEN** the user navigates back from the lesson destination
- **THEN** the topic detail screen is shown again with its content and module expansion state preserved
