# Proposal

## Why

`feature/topics/presentation` now mixes the catalogue screen, the topic detail screen, and shared presentation helpers. `TopicDetailScreen.kt` alone is 499 lines. As Study, Quiz, and Review screens arrive, this folder will become harder to navigate and the detail screen will be harder to review or preview in pieces.

## What Changes

- Split `feature/topics/presentation` into `catalog`, `detail`, and `common` subpackages.
- Move the catalogue screen, ViewModel, UI state, and `TopicCard` into `presentation/catalog`.
- Move the detail screen, ViewModel, and UI state into `presentation/detail`, and split `TopicDetailScreen.kt` into a thin screen plus focused components: header, module section, lesson row, status state, back button, and lesson-status presentation.
- Move `AppErrorMessages`, `TopicLabels`, and `ProgressBar` into `presentation/common`.
- Mirror the package split in `shared/test` and update imports.
- **No behavior changes**: routes, endpoints, UI copy, state transitions, and persistence stay exactly as they are.

## Capabilities

### New Capabilities

None. This is a pure structural refactor, so the change sets `skip_specs: true` and does not alter specs.

### Modified Capabilities

None.

## Impact

- Shared presentation packages and imports only; no API, domain, database, navigation contract, or dependency changes.
- New detail component files under `presentation/detail/components`.
- Test package moves and import updates.
- Verify with `./kotlin test -p android`, `./kotlin build -p android`, and a smoke launch of the Topics → Topic detail flow.
