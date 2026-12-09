# lesson-detail Specification

## Purpose

Defines how the app loads one lesson's Markdown body from the server and presents it with its topic and module context, readable content blocks, and failure states.

## Requirements

### Requirement: Lesson detail loading

When the lesson screen opens, the app SHALL request `GET /lessons/{id}` with the identifier supplied by navigation and SHALL show a loading state until the request settles.

#### Scenario: Successful load

- **WHEN** the lesson screen opens for an existing lesson and the server returns the lesson payload
- **THEN** the screen shows that lesson's title, context, question count, and content

#### Scenario: Loading state

- **WHEN** the lesson request is in flight
- **THEN** the screen shows a loading state instead of empty content

#### Scenario: Selected lesson identifier

- **WHEN** navigation opens the lesson screen for a lesson identifier
- **THEN** the request uses that same identifier

### Requirement: Lesson context and title

The lesson screen SHALL show the lesson title, its topic and module names from the payload, and its question count.

#### Scenario: Context from payload

- **WHEN** the lesson payload names the topic and module
- **THEN** the screen shows both names as context above the lesson title

#### Scenario: Question count

- **WHEN** the lesson reports a question count
- **THEN** the screen shows that count as a question label, using the singular form for one question

#### Scenario: Zero questions

- **WHEN** the lesson reports zero questions
- **THEN** the screen shows a zero-question label instead of hiding the meta line

### Requirement: Markdown content rendering

The screen SHALL render the lesson `contentMd` as readable content, supporting headings, paragraphs, bold, italic, inline code, unordered lists, ordered lists, fenced code blocks, and blockquotes, and SHALL render unsupported syntax as plain text instead of dropping it.

#### Scenario: Formatted body

- **WHEN** the content contains headings, paragraphs, bold, italic, inline code, and lists
- **THEN** the screen renders each part with its matching text style and list structure

#### Scenario: Unsupported syntax

- **WHEN** the content contains Markdown the renderer does not support, such as a table or raw HTML
- **THEN** the screen still shows its text rather than omitting or failing the lesson

### Requirement: Callouts and code blocks

The screen SHALL render a blockquote that begins with `Mental model:` or `Gotcha:` as a labeled callout with that label, SHALL render other blockquotes as quotes, and SHALL render fenced code blocks with monospace text and their fence language label when present.

#### Scenario: Mental model callout

- **WHEN** a blockquote begins with `Mental model:`
- **THEN** the screen shows a callout labeled `Mental model` containing the remaining text

#### Scenario: Gotcha callout

- **WHEN** a blockquote begins with `Gotcha:`
- **THEN** the screen shows a callout labeled `Gotcha` containing the remaining text

#### Scenario: Other blockquote

- **WHEN** a blockquote does not begin with either callout label
- **THEN** the screen shows it as a quote without inventing a label

#### Scenario: Fenced code block

- **WHEN** the content contains a fenced code block with a language, such as `sql`
- **THEN** the screen shows the code in monospace with the language label and preserves line breaks

### Requirement: Failure states and retry

The lesson screen SHALL show a recoverable error with retry when the request fails for a transient reason, and SHALL show a not-found state with a back action when the server reports that the lesson does not exist.

#### Scenario: Transient failure

- **WHEN** the request fails because of a network, timeout, server, or response-decoding failure
- **THEN** the screen shows an error message and a retry action

#### Scenario: Retry succeeds

- **WHEN** the user retries after a transient failure and the server returns the lesson
- **THEN** the content replaces the error state

#### Scenario: Lesson not found

- **WHEN** the server reports that the lesson does not exist
- **THEN** the screen shows a not-found message and a back action

### Requirement: Accessible lesson content

The lesson screen SHALL convey its structure through text and semantics rather than color or layout alone, and its back action SHALL have an accessible label.

#### Scenario: Screen reader structure

- **WHEN** a screen reader reads the lesson
- **THEN** headings, callout labels, lists, and code are announced as readable text

#### Scenario: Back action is labeled

- **WHEN** a screen reader focuses the back action
- **THEN** it announces that the action goes back
