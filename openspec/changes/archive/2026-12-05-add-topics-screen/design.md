# Design

## Context

See `proposal.md` for motivation. Existing foundations this builds on:

- `HttpClientFactory` and `AppConfig`, with the base URL supplied by the `build-config` plugin's generated `BuildConfig`.
- `runCatchingApp` / `AppError` for failure reporting and `DispatcherProvider` for injectable dispatchers.
- Room 3 with a version-1 `AppDatabase` containing only `MetadataEntity`; schema export per target.
- Typed Navigation Compose routes with `HomeRoute` as the start destination.
- Koin graph assembled in `appModules`, with platform modules for database and preferences.

## Goals / Non-Goals

**Goals:**

- One vertical slice that proves the network → persistence → ViewModel → Compose flow.
- Correct cold-start behavior: cached content first, network refresh second.
- A screen structure future features can copy.

**Non-Goals:**

- Topic detail, quiz flows, pull-to-refresh, pagination, search, or filters.
- Server-driven failure recovery beyond retry.
- Localization; strings stay in English for now.
- iOS runtime verification (no Xcode on this machine).

## Decisions

### 1. Feature package with data/domain/presentation

Add `feature/topics/` with `data` (DTO, entity, DAO, API, mapper, repository), `domain` (model, repository interface), and `presentation` (UI state, ViewModel, screen). Shared pieces stay in `core`.

**Why:** matches the package layout reserved by the bootstrap; feature code can later become a module without moving call sites.

### 2. Separate DTO, entity, and domain models

`TopicDto` mirrors the wire format, `TopicEntity` mirrors the table, and `Topic` is what UI consumes. Mappers are small, pure, and unit-tested.

**Why:** the payload aliases and Room constraints diverge over time; hiding that behind mappers avoids coupling UI to either.

### 3. Tolerant date parsing, strict snapshot writes

`mastery` is a nullable `Double` in `[0, 1]`. `lastStudiedAt` is an ISO-8601 string parsed to an instant; an unparseable value maps to `null` instead of failing the whole sync, and is logged. The whole snapshot is written only after a successful fetch and complete mapping.

**Why:** one malformed timestamp should not blank the catalogue, while a failed request must never partially replace cached data.

### 4. Room schema version 2 with destructive fallback

`TopicEntity` stores: `id` (PK), `title`, `description`, `mastery` (REAL nullable), `coverageCompleted`, `coverageTotal`, `coverageRatio`, `lastStudiedAtEpochMillis` (INTEGER nullable), `sortIndex` (INTEGER). The DAO observes `ORDER BY sortIndex` and exposes a transactional `replaceAll` (delete + upsert). `AppDatabase` moves to version 2 and uses destructive fallback.

**Why:** there are no shipped installs, so a migration for the single-device database adds no value. `sortIndex` preserves server order, which has no natural key.

**Alternatives:** store the raw JSON payload — rejected because queries and future per-topic updates would be awkward. Keep a separate coverage table — over-modeled for an embedded value object.

**Trade-off:** destructive fallback must be replaced by migrations before any release. Recorded in risks.

### 5. Repository plus one sync use case

`TopicsRepository` exposes `observeTopics(): Flow<List<Topic>>` from Room and `refresh(): Result<Unit>` that fetches, maps, and replaces the snapshot; `TopicsApi` stays a thin `GET topics` client. `SyncTopicsUseCase` is the ViewModel's only dependency: it exposes `topics`, owns the single-flight guard around `refresh()`, and keeps that policy out of the UI layer. `TopicDao` sits behind the repository so tests can use fakes.

**Why:** the repository stays a pure data boundary; the use case is the one place that decides when a refresh may run. It is not a pass-through — it carries the policy and is tested on its own.

**Alternative:** ViewModel calls the repository directly — rejected by decision; it would put sync policy (concurrency, refresh rules) into presentation code.

### 6. Cached-first ViewModel state

`TopicsUiState` is a sealed interface: `Loading`, `Empty`, `Content(topics, isRefreshing, refreshError)`, `Error(message)`. The ViewModel collects `SyncTopicsUseCase.topics`, calls `refresh()` once in `init`, and exposes `retry()`; the use case guarantees concurrent calls do not start a second request. The state uses `stateIn(viewModelScope, WhileSubscribed(5_000), Loading)`.

- Stored topics → `Content` immediately, with `isRefreshing = true` during the network call.
- Refresh failure with cache → `Content` plus `refreshError`, shown as an inline banner.
- Failure with no cache → `Error` with retry.
- Successful empty response → `Empty`.

**Why:** satisfies the cached-first requirement and makes each state testable without Compose.

### 7. Screen composition

One `LazyColumn`:

1. Header: "Topics", `N topics · M questions` (M = sum of coverage totals), custom three-bar icon drawn with `Canvas` (avoids the extended icons dependency).
2. Refresh error banner when present.
3. Topic cards: title, mastery `76%` or `—`, mastery bar, `completed/total` studied, coverage bar from `ratio`, footer "last studied …" or "Not studied yet".
4. Empty/error/loading variants replace the list body.

Relative dates: under 7 days render `Nd ago`, otherwise `d MMM`; month names come from a small fixed short-name table to stay locale-independent for now. Accessibility: cards expose a content description combining title and progress.

### 8. Navigation

Add `@Serializable data object TopicsRoute`, set it as `AppNavHost`'s start destination, and delete `HomeRoute`/`HomeScreen`. The `app-shell` spec's navigation requirement is updated in this change.

### 9. Android cleartext only for development hosts

Add `INTERNET` to the manifest and a network-security config permitting cleartext for `10.0.2.2` and `localhost` only. Do not set `usesCleartextTraffic="true"` globally.

**Why:** the dev server is HTTP; scoping keeps release traffic HTTPS-only by default.

### 10. kotlinx-datetime for parsing and relative labels

Add `org.jetbrains.kotlinx:kotlinx-datetime`. Parse ISO instants, store epoch millis, and compare against the current clock. If the library's `Instant` aliases `kotlin.time.Instant` in this version, use the stdlib type at the boundary.

## Risks / Trade-offs

- **Coverage `ratio` can disagree with `completed/total`** → trust `ratio` for the bar (server intent) and show the raw counts; note this so the contract owner can align them.
- **`mastery` is null in the sample data** → the placeholder path is the first-run visual, so it must look intentional, not broken.
- **Destructive DB fallback** → acceptable pre-release; a migration is required before shipping.
- **Tolerant date parsing hides bad timestamps** → log the raw value at debug level; the UI shows "Not studied yet".
- **Dev server must run for end-to-end verification** → run a local stub serving the documented payload at `:3000` during emulator checks if the real backend is unavailable; it is a test aid, not committed.
- **Room DAO runtime tests cannot run on the host JVM** (existing limitation with the bundled driver) → DAO correctness is covered by KSP generation plus schema export; runtime checks happen on device or in the iOS follow-up.
- **Concurrent refresh calls are dropped, not queued** → the use case's single-flight guard returns success for a caller that arrives while a refresh is running; the UI never issues overlapping refreshes, and the trade-off keeps errors unambiguous.
- **Cleartext config is development-only** → keep the allow-list narrow and revisit when a real backend URL exists.
- **iOS remains uncompiled** → its Topics screen is written but verified in the Xcode follow-up.

## Migration Plan

1. Add the dependency, schema, and data layer; the app still shows Home, so the build stays green.
2. Add the ViewModel and screen, then switch the start destination and delete Home in one step.
3. Database version 2 drops the pre-release database on first launch; no data migration is attempted.
4. Rollback is reverting the change; no external state.

## Open Questions

None that affect specs or the task breakdown.
