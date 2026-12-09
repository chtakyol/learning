# Tasks

## 1. Catalogue and shared presentation packages

- [x] 1.1 Create `presentation/catalog` and `presentation/catalog/components`, move `TopicsScreen`, `TopicsViewModel`, `TopicsUiState`, and `TopicCard`, and update their package declarations/imports. Verify `./kotlin build -p android` compiles.
- [x] 1.2 Create `presentation/common`, move `AppErrorMessages`, `TopicLabels`, and `ProgressBar`, and update imports in the catalogue and detail code. Verify the Android build still compiles.
- [x] 1.3 Move `TopicsViewModelTest` and `TopicLabelsTest` into the matching `presentation/catalog` and `presentation/common` test packages and update imports. Verify `./kotlin test -p android` passes.

## 2. Detail package and component split

- [x] 2.1 Create `presentation/detail`, move `TopicDetailScreen`, `TopicDetailViewModel`, and `TopicDetailUiState`, and update `AppNavHost`/`AppModules` imports. Verify the Android build compiles.
- [x] 2.2 Split the detail screen into `TopicDetailHeader`, `ModuleSection`, `LessonRow`, `DetailStatusState`, `BackButton`, `LessonStatusUi`, and `TopicDetailPreviews`; keep `TopicDetailScreen` as the state-dispatch/list entry. Verify previews compile and the screen has no behavior or copy changes.
- [x] 2.3 Move `TopicDetailViewModelTest` into `presentation/detail` and update imports. Verify `./kotlin test -p android` passes.

## 3. Refactor verification

- [x] 3.1 Run `./kotlin test -p android` and `./kotlin build -p android`; confirm all tests pass and the build is green.
- [x] 3.2 Smoke-launch the app and open Topics → Relational Database; confirm the header, modules, lesson statuses, collapse, and back behavior are unchanged.
- [x] 3.3 Run `openspec validate refactor-topics-package-layout --strict` and resolve any warnings.

## Workflow follow-up

- Archive the refactor after review and verification.
