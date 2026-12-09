# Design

## Context

See `proposal.md`. `TopicsViewModel`, `TopicDetailViewModel`, and `LessonDetailViewModel` derive screen state with `combine` and `stateIn(WhileSubscribed(5_000), Loading)`. `QuizViewModel` currently assigns a sealed `_uiState` imperatively for both loading and interaction.

## Goals / Non-Goals

**Goals:**

- Derive `uiState` from flows with the same lifecycle rule as the other screens.
- Preserve the quiz state machine and every observable result.
- Keep the refactor local to `QuizViewModel` and its tests.

**Non-Goals:**

- Removing the init-time load.
- Changing the quiz UI, scoring rules, or navigation.
- Extracting a shared generic view-model base.

## Decisions

### 1. Three source flows, one derived state

`QuizViewModel` keeps:

- `loading: MutableStateFlow<Boolean>` set around the request.
- `loadResult: MutableStateFlow<Result<QuestionSet>?>` holding the latest load outcome; `null` before the first request settles.
- `session: MutableStateFlow<Session?>` holding the current quiz session after a successful load.

`Session` is an internal data class with `questions`, `index`, `selectedOptionIds`, `checked`, `answerCorrect`, `correctCount`, and `finished`. A finished session maps to `Results`; otherwise it maps to `InProgress`.

`uiState` combines the three flows in priority order:

1. loading -> `Loading`
2. no result -> `Loading`
3. failure -> `NotFound` for HTTP 404, otherwise `Error(message)`
4. successful empty set -> `Empty`
5. no session yet -> `Loading`
6. finished session -> `Results`
7. otherwise -> `InProgress`

`stateIn` uses `viewModelScope`, `SharingStarted.WhileSubscribed(5_000)`, and `Loading` as the initial value.

**Why:** this mirrors the other view models while keeping the quiz's event state in one place. The session flow is the only imperative part because selections and checking are user events, not a server stream.

**Alternative:** derive the entire quiz from one `MutableStateFlow`. Rejected because the user asked for the load/result `combine` pattern and because the other screens already use it.

### 2. Keep the load and interaction rules identical

`retry()` keeps the active-job guard. It sets `loading = true`, clears the session, stores the repository result, initializes a session when the set is non-empty, then sets `loading = false`.

`selectOption`, `checkAnswer`, and `next` mutate only the `session` flow, using the same rules as today: single/true-false replace, multi toggles, checking requires a selection and locks, multi-select needs an exact match, next advances or finishes, and the final score is `correctCount / questions.size`.

### 3. Tests

Existing tests assert `uiState.value` or collect it; both still work because `stateIn` exposes a `StateFlow`. Preserve every assertion. If the combine hop requires it, add `advanceUntilIdle`/`runCurrent` for timing only.

## Risks / Trade-offs

- **Extra combine hop changes test timing** -> run the quiz suite and adjust dispatcher advancement only, never expected values.
- **No collector at construction** -> `stateIn` starts upstream work on first subscription; the initial `Loading` covers the gap, matching the other screens. The request still starts in `init`.
- **Session flow duplicates some state fields** -> accepted; it is the smallest representation that keeps load and interaction state separable.

## Migration Plan

1. Refactor `QuizViewModel` to the derived-state structure.
2. Run `QuizViewModelTest`, then the full shared suite and Android build.
3. Smoke-check the quiz flow on the emulator: answering, feedback, next, results, and error/retry.
4. Rollback is reverting the view model; no data or API state changes.
