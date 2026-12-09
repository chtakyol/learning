# Tasks

## 1. Quiz ViewModel state

- [x] 1.1 Refactor `QuizViewModel` to expose `uiState` via `combine`/`stateIn(WhileSubscribed(5_000))`, deriving loading, empty, 404, error, in-progress, and results from `loading`, `loadResult`, and `session` flows while keeping `init { retry() }` and the overlapping-load guard. Verify `QuizViewModelTest` passes with unchanged assertions.
- [x] 1.2 Run `./kotlin test -p android` and confirm all 98 tests pass.

## 2. Refactor verification

- [x] 2.1 Run `./kotlin build -p android` and confirm the build is green.
- [x] 2.2 Smoke-check the quiz on the emulator: answer a question, check feedback, advance, finish with a score, and verify error + retry are unchanged.
- [x] 2.3 Run `openspec validate refactor-quiz-viewmodel-state --strict` and resolve any warnings.

## Workflow follow-up

- Archive the refactor after review and verification.
