# Design

## Context

See `proposal.md` for motivation. The existing Topics feature already has:

- `TopicsApi` with `GET topics`, `TopicsRepository` backed by Room, and `SyncTopicsUseCase` for the catalogue's cached-first launch policy.
- `TopicsScreen`, `TopicsViewModel`, and `TopicCard` in `feature/topics/presentation`.
- Typed Navigation Compose routes with `TopicsRoute` as the start destination and Koin view-model registration.
- A shared `AppError`/`Result` failure contract and `AppError.toUserMessage()` in the topics presentation layer.
- A design reference for this screen in Penpot (`Primer - Design v1`, frame `02 Topic detail`). The app still uses its existing Material 3 blue theme; migrating the whole app to the Penpot palette is a separate change.

The detail endpoint is an external server contract. This design consumes it; it does not implement NestJS or Prisma code.

## Goals / Non-Goals

**Goals:**

- Prove a one-shot network read that maps a nested payload into a stable domain model.
- Add the first secondary screen and the first navigation parameter in the app.
- Reuse the existing error contract and visual language instead of introducing a second pattern.
- Keep the change small enough to verify on Android without a database migration.

**Non-Goals:**

- Offline caching of topic detail. The catalogue stays cached; detail requires a request.
- Study, lesson content, quiz, and review flows.
- Lesson navigation or quiz actions on this screen.
- Server implementation, authentication, pagination, or search.
- Updating the app theme to the Penpot oxblood palette.

## Decisions

### 1. Network-only detail for this increment

`getTopic(id)` performs a single request and maps the response in memory. The catalogue remains Room-backed, but modules and lessons are not persisted.

**Why:** the endpoint is read-only, the payload changes whenever progress changes, and caching it would require a database version bump plus invalidation rules. A network-only detail keeps the first vertical slice small and avoids stale lesson statuses.

**Alternatives:** store a JSON snapshot keyed by topic id; normalize modules and lessons into Room tables. Both are better once offline detail or lesson updates are required, but they add schema and migration work that the specs do not ask for now.

**Trade-off:** tapping a topic without a network shows an error with retry, even though the catalogue is visible from cache. This is acceptable for the first detail increment and is recorded as a risk.

### 2. Extend the existing topics API and repository

Add `TopicsApi.getTopic(id)` and `TopicsRepository.getTopic(id): Result<TopicDetail>` rather than creating a second API/repository pair.

**Why:** the detail is the same server resource and belongs to the same feature. Reusing the existing graph keeps Koin wiring and test fakes small.

**Alternative:** a separate `TopicDetailRepository` and `TopicDetailApi`; rejected as an extra layer for one call. If detail grows its own cache or policy, it can split later.

The request uses the identifier from navigation as a path segment: `topics/{id}`. The identifier is a UUID in the current contract, so no additional encoding layer is needed.

### 3. DTO, domain, and tolerant mapping

Add:

- `TopicDetailDto` with the topic summary fields plus `modules`.
- `ModuleDto` with `id`, `title`, `lessonCount`, `completedCount`, `mastery`, `lessons`.
- `LessonDto` with `id`, `title`, `status`, and nullable timestamps.

The domain model flattens coverage into `completed`, `total`, and `ratio`, matching the existing `Topic` model, and contains `TopicModule`/`Lesson` with a `LessonStatus` enum.

Mapping rules:

- `lastStudiedAt` is parsed with the existing tolerant `parseInstantOrNull`; an unparseable value becomes `null` and is logged.
- Lesson timestamps are present in the DTO but not carried into the v1 domain model because this screen does not display them. They can be added when Study needs them.
- Status mapping: `not_started` → `NotStarted`, `studied` → `Studied`, `quizzed` → `Quizzed`, `has_mistakes`/`needs_review`/`review` → `NeedsReview`, anything else → `NotStarted` with a debug log.

**Why:** one malformed date or a new server status must not blank the screen. Keeping DTOs separate from UI models matches the existing topics pattern.

**Assumption to confirm with the server contract:** the unresolved-mistakes wire value. The alias set above keeps the screen working if the server uses `needs_review` or `review`; if it uses a different value, only the mapping table changes.

### 4. ViewModel owns the one-shot load; no use case

`TopicDetailViewModel(topicId, repository)` exposes `TopicDetailUiState`:

- `Loading`
- `Content(topic)`
- `NotFound`
- `Error(message)`

`init` starts the load. `retry()` starts it again. A job guard prevents overlapping requests. `AppError.Http(code = 404)` maps to `NotFound`; every other failure maps to `Error` using the shared user-message mapping.

**Why:** there is no cross-screen policy to own. The catalogue needed `SyncTopicsUseCase` because of single-flight refresh rules; a single detail read does not. A pass-through use case would add a class without behavior.

**Alternative:** a use case for symmetry with `SyncTopicsUseCase`; rejected to avoid ceremony.

Move `AppError.toUserMessage()` out of `TopicsViewModel.kt` into its own presentation file so both view models share it.

### 5. Typed route and clickable cards

Add `@Serializable data class TopicDetailRoute(val topicId: String)`. `AppNavHost` registers a `composable<TopicDetailRoute>` that reads the id with `toRoute()` and passes it to `TopicDetailScreen`, with `popBackStack()` as the back action.

`TopicCard` gains `onClick`; `TopicsScreen` and `TopicsContent` gain an `onTopicClick: (String) -> Unit`. The card uses Material 3's clickable `Card` overload so ripple, focus, and button semantics come for free. The back stack preserves the Topics screen and its scroll state when returning.

Koin registers `viewModel { (topicId: String) -> TopicDetailViewModel(topicId, get()) }`, and the screen obtains it with `koinViewModel { parametersOf(topicId) }`.

### 6. Screen composition

`TopicDetailScreen` is a `LazyColumn` with safe-content padding:

1. Header row: a Canvas-drawn back chevron (consistent with the existing Canvas header icon, no icon dependency), title, and description.
2. Summary: mastery and coverage metrics with bars, plus the last-studied label.
3. One item per module: a clickable header with title, `completedCount/lessonCount`, optional mastery, and a `▾`/`▸` indicator. Lessons appear beneath it when expanded.
4. Lesson row: a status glyph, title, and status label. The row is not clickable in this change.

Each module keeps its own `rememberSaveable(module.id)` boolean, defaulting to `true`, so all modules start expanded and expansion survives configuration changes. Toggling is local and never triggers a request.

Status presentation: `NotStarted` → `○ Not started`, `Studied` → `✓ Studied`, `Quizzed` → `◉ Quizzed`, `NeedsReview` → `! Review`. The label is always present, so status is not color-only.

Loading, error, and not-found replace the content body. Error uses the existing retry button pattern; not-found offers a back action instead of a retry loop.

Extract the existing `ProgressBar` from `TopicCard` into a shared composable used by both the card and the detail summary. The `Metric` layout can stay local to each screen; extracting it is not worth the indirection yet.

### 7. Tests

- `TopicDetailMappersTest`: full payload, null mastery, module mastery, unknown status, invalid `lastStudiedAt`, empty module list.
- `DefaultTopicsRepositoryTest`: `getTopic` success, 404, network failure, and a MockEngine assertion that the request path contains the id.
- `TopicDetailViewModelTest`: loading → content, 404 → not found, transient failure → error, retry → content, and a concurrent retry does not start a second call.
- Extend `FakeTopicsRepository` with `getTopic` and call/result tracking; keep existing topics tests compiling.
- Add Compose previews for content, loading, error, and not-found. No Compose UI test infrastructure exists, so behavioral UI verification stays manual.

## Risks / Trade-offs

- **No offline detail** → the list is cached but tapping a topic offline shows an error. Mitigation: retry is explicit; a follow-up can cache detail if offline study becomes a requirement.
- **Status vocabulary is not fully shown in the sample** → support `has_mistakes`, `needs_review`, and `review`, fall back to `NotStarted`, and log unknown values. Confirm the contract before archiving.
- **Module counts can disagree with the lesson list** → trust the server's `lessonCount`/`completedCount` for the header and render the supplied lessons; do not recompute.
- **Coverage `ratio` can disagree with `completed/total`** → use `ratio` for the bar and show the raw counts, matching the catalogue behavior.
- **All modules expanded can produce a long screen** → the list is lazy and module headers are collapsible; current payloads are small.
- **Koin parameter injection can fail silently at runtime** → add a graph test or preview that constructs the destination with a topic id; verify on the emulator.
- **404 handling can hide a real server problem** → only HTTP 404 maps to not-found; all other HTTP codes stay recoverable errors.

## Migration Plan

1. Add DTOs, domain models, mapping, and `getTopic`; existing screens continue to compile.
2. Add the ViewModel, route, and screen; wire the navigation and card click.
3. Extract the progress bar and move the error-message mapping without changing catalogue behavior.
4. Run the full shared test suite and build the Android target.
5. Rollback is reverting the change; no database or external state changes.

## Open Questions

- Confirm the exact lesson-status strings the server emits for unresolved mistakes. The alias/fallback mapping above is deliberately tolerant, so this can be resolved without changing the specs or task breakdown.
