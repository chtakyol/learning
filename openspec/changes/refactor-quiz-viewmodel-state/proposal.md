# Proposal

## Why

`QuizViewModel` exposes an imperative `MutableStateFlow<QuizUiState>`, while the catalogue, topic detail, and lesson detail view models derive state with `combine` and `stateIn`. The quiz should use the same load/result state pattern so all screens have one state-exposure rule.

## What Changes

- Refactor `QuizViewModel` to keep `loading`, the load `Result<QuestionSet>`, and a quiz session flow, then derive `uiState` with `combine` and `stateIn(WhileSubscribed(5_000))`.
- Keep `init { retry() }`, the overlapping-load guard, and every selection, check, next, score, empty, 404, and error behavior unchanged.
- Keep the existing tests and assertions; adjust dispatcher advancement only if the extra combine hop changes emission timing.
- No UI, route, API, repository, copy, or spec changes. This is a pure refactor.

## Capabilities

### New Capabilities

- None.

### Modified Capabilities

- None. The change sets `skip_specs: true` because no spec-level behavior changes.

## Impact

- Shared presentation: `QuizViewModel` only.
- Tests: `QuizViewModelTest`; all 98 tests must stay green.
- No data, navigation, UI, dependency, or persistence changes.
