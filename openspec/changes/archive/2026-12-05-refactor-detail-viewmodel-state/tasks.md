# Tasks

## 1. Topic detail state

- [x] 1.1 Refactor `TopicDetailViewModel` to expose `uiState` via `combine`/`stateIn(WhileSubscribed(5_000))`, keep `init { retry() }`, and have `retry()` perform the repository call with the overlapping-load guard. Verify `TopicDetailViewModelTest` still covers loading, content, 404, error, retry, and the concurrent retry guard.
- [x] 1.2 Run `./kotlin test -p android` and confirm every topic detail test passes with unchanged assertions.

## 2. Lesson detail state

- [x] 2.1 Refactor `LessonDetailViewModel` the same way, preserving loading, content, 404, error, retry, and the concurrent guard. Verify `LessonDetailViewModelTest` passes.
- [x] 2.2 Run the full `./kotlin test -p android` suite and confirm all tests pass.

## 3. Refactor verification

- [x] 3.1 Run `./kotlin build -p android` and confirm the build is green.
- [x] 3.2 Smoke-check Topics → Relational Database → lesson on the emulator: topic detail content and module expansion, lesson content, back navigation, and error/retry must be unchanged.
- [x] 3.3 Run `openspec validate refactor-detail-viewmodel-state --strict` and resolve any warnings.

## Workflow follow-up

- Archive the refactor after review and verification.
