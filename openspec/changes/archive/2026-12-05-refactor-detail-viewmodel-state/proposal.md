# Proposal

## Why

`TopicsViewModel` derives its UI state with `combine` and `stateIn`, while `TopicDetailViewModel` and `LessonDetailViewModel` build state imperatively in a `MutableStateFlow`. The two detail view models should follow the same state-exposure pattern so screen state has one lifecycle rule across the feature.

## What Changes

- Rework `TopicDetailViewModel` to derive `uiState` from loading and result flows with `combine`/`stateIn(WhileSubscribed(5_000))`, keep `init { retry() }`, and have `retry()` perform the repository call with the existing overlapping-load guard.
- Apply the same structure to `LessonDetailViewModel`.
- Adjust the two ViewModel tests only where subscription timing requires it; keep every existing state and retry assertion.
- No changes to screens, routes, DTOs, repository behavior, copy, or specs. This is a pure refactor with no externally observable behavior change.

## Capabilities

### New Capabilities

- None.

### Modified Capabilities

- None. The change sets `skip_specs: true` because no spec-level behavior changes.

## Impact

- Shared presentation: `TopicDetailViewModel` and `LessonDetailViewModel`.
- Tests: `TopicDetailViewModelTest` and `LessonDetailViewModelTest`; all tests must stay green.
- No navigation, UI, API, data, or dependency changes.
