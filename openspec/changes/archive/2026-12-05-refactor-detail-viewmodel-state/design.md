# Design

## Context

See `proposal.md`. `TopicsViewModel` already exposes screen state by combining `syncTopics.topics`, a refreshing flag, and an error flow with `stateIn(WhileSubscribed(5_000), Loading)`. Both detail view models instead assign a sealed `_uiState` imperatively.

## Goals / Non-Goals

**Goals:**

- Use one state-exposure pattern for catalogue, topic detail, and lesson detail.
- Keep every existing state, retry, and overlapping-load behavior identical.
- Keep the refactor local to the two view models and their tests.

**Non-Goals:**

- Removing the init-time load; `TopicsViewModel` also starts work from `init`.
- Extracting a shared generic "detail view model" base class.
- Screen, route, repository, or UI changes.

## Decisions

### 1. Derive detail state with `combine` and `stateIn`

Each detail view model exposes two private flows:

- `loading: MutableStateFlow<Boolean>` set around the request.
- `result: MutableStateFlow<Result<T>?>` holding the latest repository outcome; `null` before the first request settles.

`uiState` maps them in priority order:

1. `loading == true` -> `Loading`
2. `result == null` -> `Loading`
3. success -> `Content`
4. HTTP 404 -> `NotFound`
5. any other failure -> `Error(message)`

`stateIn` uses `viewModelScope`, `SharingStarted.WhileSubscribed(5_000)`, and `Loading` as the initial value, matching `TopicsViewModel`.

`retry()` keeps the active-job guard and performs the repository call directly. `init` still calls `retry()`.

**Why:** loading wins while a request runs, so a stale result never flashes during retry; the latest result survives while the screen is unsubscribed for the same five-second window the catalogue uses.

**Alternative:** keep the imperative `MutableStateFlow<UiState>`. Rejected because the user asked for the catalogue's pattern and because two state mechanisms for three screens invite drift.

### 2. Keep error mapping local

Each view model keeps its existing `toAppError()` / `toUserMessage()` handling inside the success/failure mapping. A shared base class would need type parameters for two small classes and would hide the state mapping; the duplication is preferable to indirection.

### 3. Tests

Existing tests collect `uiState` with Turbine, so `WhileSubscribed` activates the upstream flows in the same way the screen does. Preserve the current assertions; add `advanceUntilIdle`/`runCurrent` only if the extra combine hop changes emission timing. A concurrent retry must still issue exactly one repository call.

## Risks / Trade-offs

- **Extra combine hop changes test timing** -> run both ViewModel suites and adjust only dispatcher advancement, not assertions.
- **No collector at construction** -> `stateIn` starts upstream work on first subscription; the initial `Loading` value covers the gap, matching the catalogue. Request work still starts in `init`, as today.
- **Duplicated mapping between the two view models** -> accepted for two small classes; extract a base only if a third detail screen appears.

## Migration Plan

1. Refactor `TopicDetailViewModel`; run its tests.
2. Refactor `LessonDetailViewModel`; run its tests.
3. Run the full shared suite and Android build.
4. Smoke-check topic detail and lesson detail on the emulator; return behavior and retry must be unchanged.
5. Rollback is reverting the two view models; no data or API state changes.
