# Design

## Context

See `proposal.md` for motivation. `feature/topics` is one bounded context with a shared API, repository, domain models, and two screens. The shared data and domain layers are small and cohesive; the presentation layer is where the catalogue, detail, and shared helpers currently mix. `TopicDetailScreen.kt` is 499 lines and holds the screen, components, status mapping, preview sample data, and previews.

## Goals / Non-Goals

**Goals:**

- Give each screen a predictable presentation package without changing behavior.
- Keep the shared API/repository/models in the same feature, avoiding a detail-to-catalogue package dependency.
- Make the detail screen easy to review by separating its components and previews.

**Non-Goals:**

- No Gradle module split, no top-level `feature/topicdetail`, no data/domain move.
- No UI redesign, copy changes, state changes, route changes, or API changes.
- No new tests beyond package/import updates.

## Decisions

### 1. Split presentation by screen inside `feature/topics`

```
feature/topics/presentation/
  catalog/
    TopicsScreen.kt
    TopicsViewModel.kt
    TopicsUiState.kt
    components/TopicCard.kt
  detail/
    TopicDetailScreen.kt
    TopicDetailViewModel.kt
    TopicDetailUiState.kt
    TopicDetailPreviews.kt
    components/
      TopicDetailHeader.kt
      ModuleSection.kt
      LessonRow.kt
      DetailStatusState.kt
      BackButton.kt
      LessonStatusUi.kt
  common/
    AppErrorMessages.kt
    TopicLabels.kt
    ProgressBar.kt
```

**Why:** both screens share `TopicsApi`, `TopicsRepository`, `TopicDetail`, and the Koin graph. A top-level `feature/topicdetail` would import back into `feature/topics`, which is the wrong dependency direction for a future module split. Screen subpackages solve the navigation problem without inventing a shared-core package.

**Alternative:** top-level `feature/topics` + `feature/topicdetail` + shared core. Deferred until detail owns its own data/cache or becomes a Gradle module.

### 2. Keep data and domain where they are

`data/` and `domain/` stay under `feature/topics`. The detail DTO/mapper and the shared repository are one resource contract; splitting them now would add a package boundary with no ownership benefit.

### 3. Split the detail screen into focused files

- `TopicDetailScreen.kt`: screen entry, state dispatch, list composition.
- `TopicDetailHeader.kt`: title, description, summary metrics, last-studied label.
- `ModuleSection.kt`: collapsible module header and lesson list.
- `LessonRow.kt`: one lesson row and its accessibility description.
- `DetailStatusState.kt`: loading/error/not-found scaffold.
- `BackButton.kt`: the Canvas back affordance and its description.
- `LessonStatusUi.kt`: status label, glyph, and color mapping.
- `TopicDetailPreviews.kt`: sample content and the four state previews.

**Why:** the current file mixes layout, behavior, and preview data. Focused files make review and future testing easier without changing the composition.

### 4. Shared presentation helpers move to `common`

`AppErrorMessages`, `TopicLabels`, and `ProgressBar` are used by both screens and belong in a neutral subpackage rather than under `catalog` or `detail`.

### 5. Mirror the split in tests

Move `TopicsViewModelTest` and `TopicLabelsTest` to the matching packages. Leave data/domain tests and `FakeTopicsRepository` where they are; they are shared fixtures, not presentation code.

## Risks / Trade-offs

- **Import churn** → compile and test after each move group; keep package declarations aligned with directories.
- **Visibility changes** → components shared across detail files must be `internal`; keep screen-level previews `private`.
- **Koin/navigation imports** → update `AppModules` and `AppNavHost` in the same step as the screen moves.
- **Pure refactor drift** → do not edit layout, copy, or state logic while moving; run the existing tests and a smoke launch.

## Migration Plan

1. Create the new presentation directories and move catalogue files; update package declarations/imports; compile.
2. Move detail files and split the screen; update imports and previews; compile.
3. Move common files and tests; update imports; run the full test suite and Android build.
4. Smoke-launch Topics → detail and verify the route and content are unchanged.
5. Rollback is reverting the file moves; no data or external state changes.

## Open Questions

None; this is a mechanical layout refactor.
