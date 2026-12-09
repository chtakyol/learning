# Spec Delta

## ADDED Requirements

### Requirement: Quiz entry

When the lesson reports at least one question, the lesson screen SHALL show a quiz action labeled with the question count and SHALL open the quiz for that lesson's topic and lesson identifiers.

#### Scenario: Quiz action shown

- **WHEN** the lesson reports a question count greater than zero
- **THEN** the screen shows a quiz action with that count, using the singular form for one question

#### Scenario: No questions

- **WHEN** the lesson reports zero questions
- **THEN** the screen does not show a quiz action

#### Scenario: Opening the quiz

- **WHEN** the user activates the quiz action
- **THEN** the app opens the quiz for the lesson's topic and lesson identifiers
