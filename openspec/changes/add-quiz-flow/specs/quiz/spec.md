# Spec Delta

## Purpose

Defines how the app loads a lesson's question set and runs a locally scored quiz session with selectable answers, correctness feedback, and a final result.

## ADDED Requirements

### Requirement: Quiz loading

When the quiz screen opens, the app SHALL request `GET /questions/{topicId}/{lessonId}` using the identifiers supplied by navigation and SHALL show a loading state until the request settles.

#### Scenario: Successful load

- **WHEN** the quiz opens for an existing lesson and the server returns its questions
- **THEN** the screen shows the first question in the set

#### Scenario: Loading state

- **WHEN** the question request is in flight
- **THEN** the screen shows a loading state instead of empty content

#### Scenario: Identifiers from navigation

- **WHEN** navigation opens the quiz for a topic and lesson
- **THEN** the request uses that same topic and lesson identifier

### Requirement: Question presentation

The quiz SHALL show one question at a time in ascending `sortOrder`, with its prompt, options in ascending `sortOrder`, and optional code text and language, and SHALL support single choice, true/false, and multi-select questions.

#### Scenario: First question

- **WHEN** the question set arrives
- **THEN** the screen shows the first question, its options, and the current position in the set

#### Scenario: Code question

- **WHEN** a question includes `codeText`
- **THEN** the screen shows the code in monospace and shows its language label when present

#### Scenario: Multi-select

- **WHEN** a question has type `multi_select`
- **THEN** its options are presented as multiple selectable choices

#### Scenario: Single choice and true/false

- **WHEN** a question has type `single_choice` or `true_false`
- **THEN** selecting an option replaces any previous selection for that question

#### Scenario: Unrecognized type

- **WHEN** a question reports a type the app does not recognize
- **THEN** the screen still presents it as a single-choice question instead of failing

#### Scenario: Empty set

- **WHEN** the response contains no questions
- **THEN** the screen shows an empty state with a back action

### Requirement: Answer selection

The quiz SHALL require at least one selected option before the answer can be checked, and SHALL prevent changing the selection after the answer is checked.

#### Scenario: No selection

- **WHEN** the user has not selected an option
- **THEN** the check action is unavailable

#### Scenario: Selection enables checking

- **WHEN** the user selects an allowed option
- **THEN** the check action becomes available

#### Scenario: Locked after checking

- **WHEN** the answer has been checked
- **THEN** further option changes for that question are ignored and the next action is shown

### Requirement: Answer feedback

After checking an answer, the quiz SHALL state whether the answer was correct, SHALL identify the correct option or options, and SHALL show the question explanation.

#### Scenario: Correct answer

- **WHEN** the selected option or options exactly match the correct answer
- **THEN** the screen marks the answer correct and shows the explanation

#### Scenario: Incorrect answer

- **WHEN** the selection does not match the correct answer
- **THEN** the screen marks the answer incorrect, identifies the correct options, and shows the explanation

#### Scenario: Multi-select exact match

- **WHEN** a multi-select question has multiple correct options
- **THEN** the answer is correct only when every correct option is selected and no incorrect option is selected

#### Scenario: Explanation absent

- **WHEN** a question has no explanation
- **THEN** the feedback still states correctness without an empty explanation block

### Requirement: Quiz progression and result

The quiz SHALL advance through the questions in order after each checked answer and SHALL show a final score when the last question is completed.

#### Scenario: Next question

- **WHEN** the user continues after checking a non-final answer
- **THEN** the next question is shown with no selection and feedback cleared

#### Scenario: Final score

- **WHEN** the last answer is checked and the user continues
- **THEN** the screen shows the number of correct answers out of the total

#### Scenario: Local result only

- **WHEN** the quiz finishes
- **THEN** the result is shown in the session and is not sent to the server or persisted

#### Scenario: Return to lesson

- **WHEN** the user leaves the result
- **THEN** the app returns to the lesson screen that opened the quiz

### Requirement: Quiz failure states and retry

The quiz SHALL show a recoverable error with retry for transient failures and a not-found state with a back action when the server reports that the question set does not exist.

#### Scenario: Transient failure

- **WHEN** the request fails because of a network, timeout, server, or response-decoding failure
- **THEN** the screen shows an error message and a retry action

#### Scenario: Retry succeeds

- **WHEN** the user retries after a transient failure and the server returns the questions
- **THEN** the quiz starts at the first question

#### Scenario: Not found

- **WHEN** the server reports that the question set does not exist
- **THEN** the screen shows a not-found message and a back action

### Requirement: Accessible quiz controls

Quiz options, selection state, correctness feedback, and progress SHALL be exposed as text and semantics rather than color alone.

#### Scenario: Selectable options

- **WHEN** a screen reader focuses an option
- **THEN** it announces the option label and whether it is selected

#### Scenario: Correctness is not color-only

- **WHEN** feedback is shown
- **THEN** correctness is stated in text as well as visually

#### Scenario: Progress is announced

- **WHEN** a question is shown
- **THEN** its position and total are available as text
