# Design

## Context

See `proposal.md` for motivation and `specs/lesson-detail/spec.md` for the behavior contract.

The existing feature already provides the patterns this screen needs:

- `TopicsApi` and `DefaultTopicsRepository` own catalogue, topic-detail, and error/logging handling; `TopicsRepository` exposes `Result`-returning reads.
- `feature/topics/presentation` is split into `catalog`, `detail`, and `common`. `common` holds the error-message mapping, labels, and `ProgressBar`; `detail` holds a Canvas-drawn `BackButton` and a `DetailStatusState`.
- Typed routes live in `navigation/AppNavHost.kt`; Koin registers parameterized view models with `parametersOf(...)`.
- The shared module has no Markdown or rich-text dependency, and the app still uses its existing Material 3 blue theme. The Penpot oxblood migration is a separate change.
- The lesson endpoint is an external server contract. This design consumes it; it does not implement NestJS or Prisma code.

## Goals / Non-Goals

**Goals:**

- Add a second one-shot network read without changing the catalogue or topic-detail data paths.
- Keep lesson presentation coherent with the existing `catalog`/`detail`/`common` split.
- Render the observed `contentMd` subset with testable, dependency-free parsing.
- Keep navigation typed and keep the feature graph small.

**Non-Goals:**

- Quiz navigation, quiz state, or any lesson progress mutation.
- Offline caching, deep links, lesson search, or lesson-to-lesson navigation.
- A complete CommonMark implementation, syntax highlighting, tables, images, or raw HTML rendering.
- Theme migration, reading-time estimation, or a bottom CTA.

## Decisions

### 1. Keep the lesson inside the topics feature

Add `getLesson(id)` to the existing `TopicsApi` and `TopicsRepository`, and put the screen in `feature/topics/presentation/lesson`.

**Why:** the lesson is a child resource of a topic, shares the same server and error contract, and is reached from topic detail. Reusing the existing API, repository, logging, and Koin graph avoids a second slice for one endpoint. This matches the decision that data/domain stay under `feature/topics` while presentation is split by destination.

**Alternative:** a top-level `feature/lessons` slice with its own API, repository, and DI module. Deferred until lessons own independent policy such as local study state, caching, or quiz orchestration.

### 2. Lesson DTO and domain model

Add `LessonDetailDto`:

- `id`, `title`, `contentMd` (defaults to an empty string)
- `topic: LessonTopicRefDto(id, title)` and `module: LessonModuleRefDto(id, title)`
- `questionCount` (defaults to `0`)
- `progress: LessonProgressDto(lastViewedAt, completedAt)`, nullable
- `status: String`

Map to `LessonDetail` with flattened `topicId`, `topicTitle`, `moduleId`, `moduleTitle`, nullable `lastViewedAt`/`completedAt`, and the existing `LessonStatus` enum. Parse timestamps with the existing tolerant `parseInstantOrNull`; log unparseable values. Map an unknown status with `lessonStatusOf` and log it, reusing the topic-detail aliases and the `NotStarted` fallback. Progress and status are carried for future quiz/study work but are not displayed by this screen.

**Why:** flat identifiers keep navigation and future links simple; reusing `LessonStatus` avoids a second vocabulary. Tolerant parsing keeps one bad field from failing the screen.

### 3. Pure, dependency-free Markdown subset

Add `presentation/lesson/content/` with a pure parser and a Compose renderer. The parser turns `contentMd` into `List<LessonBlock>`:

- `Heading(level, text)` for ATX headings.
- `Paragraph(text)` for consecutive non-block lines.
- `BulletList(items)` and `OrderedList(items)` for consecutive `-`/`*`/`+` and `1.` lines.
- `Code(language, code)` for fenced blocks delimited by triple backticks; the info string becomes the label.
- `Callout(kind, text)` for blockquotes whose text starts with `Mental model:` or `Gotcha:`, case-insensitive and allowing optional `**` around the label.
- `Quote(text)` for every other blockquote.

Parsing rules: blank lines separate paragraphs; callout/quote text and list items accept inline formatting; an unclosed fence consumes to the end; unsupported block syntax (tables, raw HTML) stays in a paragraph as literal text; nested lists are flattened to text rather than dropped.

Inline parsing produces spans for bold, italic, inline code, and link labels. Link targets are not opened in this change: link markup renders as its label text. Unbalanced markers render literally.

**Why:** the content is a small, known subset and the project has no Markdown dependency. A pure line-based parser is deterministic in common tests and can be replaced later without changing the screen or specs.

**Alternatives:** add a multiplatform Markdown library and customize blockquotes/code; rejected for now because custom callout labels and styling would still need custom components, plus a new dependency and version-compatibility surface. A full CommonMark parser is unnecessary for the observed content.

`LessonContent` renders the blocks with Material 3 typography: headings use heading semantics; paragraphs use body styles; lists use a bullet or ordered marker with hanging indent; code uses a `surfaceContainerLow` surface, monospace `bodySmall`, a small language label, preserved line breaks, and horizontal scroll; callouts use a tinted surface with a start accent bar and an uppercase label. Mental model uses the primary accent, gotcha uses tertiary; generic quotes use `outlineVariant` and italic text. Color is always paired with the label text.

### 4. ViewModel and screen state

Add `LessonDetailViewModel(lessonId, repository)` with `LessonDetailUiState`:

- `Loading`
- `Content(lesson)`
- `NotFound`
- `Error(message)`

`init` loads, `retry()` loads again, and an active-job guard prevents overlapping requests, mirroring `TopicDetailViewModel`. `AppError.Http(code = 404)` maps to `NotFound`; every other failure maps through the shared `toUserMessage()`.

The screen parses `lesson.contentMd` with `remember(contentMd)` rather than storing blocks in state, so state stays a plain domain snapshot and parser failures cannot leak into view-model logic.

### 5. Typed route and lesson-row selection

Add `@Serializable data class LessonDetailRoute(val lessonId: String)`. Register a `composable<LessonDetailRoute>` that reads the id with `toRoute()` and calls `LessonDetailScreen(lessonId, onBack = popBackStack)`.

Thread `onLessonClick: (String) -> Unit` from `AppNavHost` through `TopicDetailScreen` and `ModuleSection` to `LessonRow`. Make the row clickable with `Role.Button` while keeping its merged accessibility description and adding the visible pressed state from `clickable`. The route carries only the lesson id; topic and module context come from the payload, and `popBackStack()` restores the existing topic screen and its `rememberSaveable` module expansion.

**Alternative:** pass `topicId` or the lesson position in the route. The payload already supplies context, and a position would be wrong for any future deep link, so neither is carried.

The breadcrumb shows the payload's topic title and module title joined by `/`. The screenshot's "Lesson 2" position is not in the payload, so the design does not invent one.

Register `viewModel { (lessonId: String) -> LessonDetailViewModel(lessonId, get()) }` and obtain it with `koinViewModel(parameters = { parametersOf(lessonId) })`.

### 6. Share the back button and status scaffold

Move the existing `BackButton` and `DetailStatusState` from `presentation/detail/components` to `presentation/common` (renaming the latter to `StatusState`) and update topic detail imports. Lesson detail reuses both.

**Why:** both secondary destinations need the same Canvas back chevron and centered loading/error scaffold. Duplicating them would drift. This is a package move with no behavior change and no spec delta.

### 7. Screen composition

`LessonDetailScreen` collects state and delegates to `LessonDetailContent`. The content state is a `LazyColumn` with safe-content padding and 20 dp horizontal insets:

1. Header item: back action, `topic / module` breadcrumb, lesson title labeled as a heading, and a `N question(s)` meta line.
2. One lazy item per parsed block, so long lessons scroll lazily.
3. No bottom quiz CTA in this change.

Loading, error, and not-found reuse `StatusState`; error offers Retry, and not-found offers a back action with lesson-specific copy. An empty `contentMd` renders the header and an empty body without failing.

### 8. Tests and verification

- `LessonDetailMappersTest`: full payload, null `progress`, unknown status, invalid timestamps, blank/absent `contentMd`, and flattened topic/module fields.
- `DefaultTopicsRepositoryTest`: add success, HTTP 404, network failure, and request-path assertions for `lessons/{id}`.
- `LessonDetailViewModelTest`: loading to content, 404 to not-found, transient failure to error, retry to content, and a concurrent retry starting only one request.
- `LessonMarkdownTest`: headings, paragraphs, inline styles, both list types, fenced code with and without a language, both callout labels (including bold and case variants), generic quotes, unsupported syntax passthrough, unclosed fences, and unbalanced inline markers.
- Extend `FakeTopicsRepository` with a lesson result and call tracking.
- Compose previews for content (with callout and code), loading, error, and not-found.
- Update `../../../../README` with the endpoint, route, network-only behavior, and the supported Markdown subset.

## Risks / Trade-offs

- **The callout convention is inferred from one sample** → the sample uses `> Mental model:`. Parse case-insensitively with optional bold, and degrade unknown labels to quotes; confirm other production lessons during verification.
- **A hand-rolled Markdown subset will meet unsupported content** → render unsupported syntax as text instead of dropping it, keep the parser pure and tested, and swap in a library later if lesson content grows tables, images, or raw HTML.
- **Links are not interactive** → render labels only and document the limitation; add link handling when content requires it.
- **Lesson metadata is richer than the screen** → map progress and status now for future use but do not display unused values, so the screen stays focused.
- **Moving `BackButton`/`StatusState` touches topic detail** → verify the topic-detail previews, tests, and emulator behavior after the move; no copy or layout changes are expected.
- **404 handling can hide a real server problem** → only HTTP 404 maps to not-found; other HTTP codes remain recoverable errors.

## Migration Plan

1. Add lesson DTOs, mapping, domain model, API, and repository methods; existing screens keep compiling.
2. Add the Markdown parser and tests, then the renderer.
3. Move the shared back button and status scaffold without behavior changes.
4. Add the ViewModel, typed route, screen, and Koin registration; wire lesson-row selection.
5. Update the README, run shared tests and the Android build, then verify the sample lesson, callouts, code, navigation, 404, error/retry, and dark mode on the emulator.
6. Rollback is reverting the change; no database or external state changes.
