# Tasks

## 1. Lesson data contract

- [x] 1.1 Add `LessonDetailDto` (topic/module refs, progress, question count, content, status), `LessonDetail`, and the lesson mapper with tolerant timestamp/status parsing. Verify `LessonDetailMappersTest` covers the full payload, null progress, unknown status, invalid timestamps, blank/absent `contentMd`, and flattened topic/module fields.
- [x] 1.2 Add `TopicsApi.getLesson(id)` and `TopicsRepository.getLesson(id): Result<LessonDetail>`. Verify `DefaultTopicsRepositoryTest` covers success, HTTP 404, network failure, and that the request path contains `lessons/` and the supplied id.
- [x] 1.3 Extend `FakeTopicsRepository` with a lesson result and call tracking, and add a reusable lesson fixture. Verify the existing topics tests and the new data tests pass with `./kotlin test -p android`.

## 2. Lesson content rendering

- [x] 2.1 Add the pure Markdown subset parser under `presentation/lesson/content` for headings, paragraphs, inline bold/italic/code/link labels, bullet and ordered lists, fenced code blocks, callouts, and quotes. Verify `LessonMarkdownTest` covers each block type, both callout labels with case/bold variants, generic quotes, unsupported syntax passthrough, an unclosed fence, and unbalanced inline markers.
- [x] 2.2 Add the `LessonContent` renderer: heading semantics, body text, list markers, monospace code surface with language label and preserved line breaks, and labeled callouts with accent bars. Verify previews compile and render a mental-model callout, a gotcha callout, a quote, and an `sql` code block.
- [x] 2.3 Move `BackButton` and `DetailStatusState` (renamed `StatusState`) from `presentation/detail/components` to `presentation/common` and update topic-detail imports. Verify the topic-detail previews, `./kotlin build -p android`, and existing tests still pass with no copy or layout changes.

## 3. Lesson destination and navigation

- [x] 3.1 Add `LessonDetailUiState` and `LessonDetailViewModel` with loading, content, not-found, and error states, retry, and an overlapping-load guard. Verify `LessonDetailViewModelTest` covers each state, 404 mapping, retry to content, and a concurrent retry starting only one request.
- [x] 3.2 Add `LessonDetailRoute(lessonId)`, register it in `AppNavHost`, and add the lesson-id Koin factory. Verify the Android build compiles and the destination reads the id from navigation.
- [x] 3.3 Build `LessonDetailScreen` with the back action, topic/module breadcrumb, lesson title, question-count meta line, rendered content blocks, and loading/error/not-found bodies. Verify `LessonDetailPreviews` renders content, loading, error, and not-found, and that no quiz CTA is present.
- [x] 3.4 Make `LessonRow` clickable with `Role.Button`, thread `onLessonClick` through `ModuleSection` and `TopicDetailScreen`, and navigate to `LessonDetailRoute`. Verify tapping a lesson opens its id and returning preserves topic content and module expansion.
- [x] 3.5 Update `../../../../README` with `GET lessons/{id}`, the typed lesson route, network-only behavior, and the supported Markdown subset. Verify the documented endpoint, payload fields, and route match the implementation.

## 4. Integration verification

- [x] 4.1 Run `./kotlin test -p android` and `./kotlin build -p android`; confirm all tests pass and the build is green.
- [x] 4.2 Serve the sample lesson payload, launch the app, and open Topics → Relational Database → lesson. Verify the breadcrumb, title, question count, body, mental-model callout, code block, and gotcha callout, then return and confirm the topic screen state is preserved.
- [x] 4.3 Verify failure and accessibility paths: return 404 for a not-found state with back, stop the server for error + retry, confirm unknown callout labels render as quotes, and check light/dark appearance plus screen-reader headings, callout labels, and code.
- [x] 4.4 Run `openspec validate add-lesson-detail --strict` and resolve any warnings.

## Workflow follow-up

- Archive the change after Android verification and review are complete.
- Verify the lesson screen on iOS in the Xcode follow-up; this change writes shared UI only.
