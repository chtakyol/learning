# Tasks

## 1. Detail data contract

- [x] 1.1 Add `TopicDetailDto`, `ModuleDto`, `LessonDto`, `TopicDetail`, `TopicModule`, `Lesson`, `LessonStatus`, and the detail mapper. Verify `TopicDetailMappersTest` covers the full payload, null mastery, module mastery, unknown status, invalid `lastStudiedAt`, and an empty module list.
- [x] 1.2 Add `TopicsApi.getTopic(id)` and `TopicsRepository.getTopic(id)` returning `Result<TopicDetail>`. Verify `DefaultTopicsRepositoryTest` covers success, HTTP 404, network failure, and that the request path contains the supplied id.
- [x] 1.3 Extend `FakeTopicsRepository` with a detail result and call tracking, and add a reusable detail fixture. Verify the existing topics tests and the new repository tests pass with `./kotlin test`.
- [x] 1.4 Document `GET /topics/{id}` and the network-only detail behavior in `../../../../README` under the Topics section. Verify the documented endpoint, payload, and test commands match the implementation.

## 2. Navigation and presentation

- [x] 2.1 Extract `AppError.toUserMessage()` into a shared presentation file and add `TopicDetailViewModel` with loading, content, not-found, and error states plus retry. Verify `TopicDetailViewModelTest` covers each state, 404 mapping, retry, and a concurrent retry starting only one request.
- [x] 2.2 Add `TopicDetailRoute`, register it in `AppNavHost`, and add the topic-id Koin factory. Make `TopicCard` clickable and thread `onTopicClick` through `TopicsScreen`/`TopicsContent`. Verify the Android build compiles and a preview or emulator tap opens the selected topic.
- [x] 2.3 Extract the existing catalogue progress bar into a shared composable and use it from `TopicCard`. Verify the existing Topics previews and tests still render and pass.
- [x] 2.4 Build `TopicDetailScreen` with the back action, title/description, summary metrics, collapsible module sections, lesson rows with status labels, and loading/error/not-found bodies. Verify previews render every state, modules start expanded, and toggling does not re-request content.

## 3. Integration verification

- [x] 3.1 Run `./kotlin build -p android` and `./kotlin test -p android`; confirm all tests pass and no schema changes are produced.
- [x] 3.2 Serve the documented sample payload from a local stub at `:3000`, launch the app, open `Relational Database`, and confirm the header, modules, and lesson statuses render in payload order. Return to Topics and confirm the catalogue and scroll state are preserved.
- [x] 3.3 Verify failure and accessibility paths: stop the stub to check error + retry; return 404 to check not-found + back; use an unknown lesson status to confirm it renders as not started; check light and dark appearance and the screen-reader summary for mastery/coverage.
- [x] 3.4 Run `openspec validate add-topic-detail --strict` and resolve any warnings.

## Workflow follow-up

- Archive the change after Android verification and review are complete.
- Verify the detail screen on iOS in the Xcode follow-up; this change writes shared UI only.
