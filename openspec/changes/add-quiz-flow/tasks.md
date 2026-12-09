# Tasks

## 1. Shared UI and error helpers

- [x] 1.1 Move `AppError.toUserMessage()` from `feature/topics/presentation/common` to `ui/AppErrorMessages.kt` and update the topics, topic-detail, and lesson-detail ViewModels. Verify `./kotlin test -p android` and `./kotlin build -p android` pass with unchanged messages.
- [x] 1.2 Move `BackButton` and `StatusState` to `ui/components/` and update the topic-detail and lesson-detail imports. Verify existing previews compile and topic/lesson behavior is unchanged.

## 2. Quiz data contract

- [x] 2.1 Add `QuestionSetDto`, `QuestionDto`, `QuestionOptionDto`, quiz domain models, and mapping with `sortOrder` and unknown-type fallback. Verify `QuestionMappersTest` covers the full payload, ordering, optional code fields, unknown type, missing options, and version.
- [x] 2.2 Add `QuizApi.getQuestions(topicId, lessonId)`, `QuizRepository`, and `DefaultQuizRepository` with the shared error/logging contract. Verify `DefaultQuizRepositoryTest` covers success, HTTP 404, network failure, and a request path containing both identifiers.
- [x] 2.3 Add `QuizModule` (API, repository, parameterized ViewModel) and include it in `appModules`. Verify `AppModulesTest` resolves the graph.
- [x] 2.4 Add `FakeQuizRepository` and question fixtures. Verify the new data tests and existing suite pass.

## 3. Quiz state machine

- [x] 3.1 Add `QuizUiState` and the load/retry path in `QuizViewModel`: loading, first question, empty set, 404, transient error, retry, and the overlapping-load guard. Verify the loading and failure tests pass.
- [x] 3.2 Add answer events: single-choice replacement, multi-select toggle, check locking, correct/incorrect evaluation, multi-select exact match, next-question reset, and final score. Verify the interaction and scoring tests pass.

## 4. Quiz screen and navigation

- [x] 4.1 Build the in-progress quiz screen: back action, `Question X of N`, progress indicator, prompt, optional code block, selectable option rows, feedback with explanation, and the Check/Next action. Verify previews for single choice, multi-select with code, correct and incorrect feedback.
- [x] 4.2 Add the results state and loading/empty/error/not-found bodies with retry or back. Verify previews for results and every failure state.
- [x] 4.3 Add `QuizRoute(topicId, lessonId)`, register it in `AppNavHost`, and wire the Koin parameters. Verify the Android build compiles and the destination reads both identifiers.
- [x] 4.4 Add the lesson bottom CTA (`Quiz me · N questions`) with `onStartQuiz`, hide it for zero questions, and navigate to the quiz with the lesson's topic/lesson ids. Verify lesson previews and the Android build.
- [x] 4.5 Document `GET questions/{topicId}/{lessonId}`, the quiz route, local scoring, and the new feature slice in `../../../README`.

## 5. Integration verification

- [x] 5.1 Run `./kotlin test -p android` and `./kotlin build -p android`; confirm all tests pass and the build is green.
- [x] 5.2 With the sample question payload, launch the app, open a lesson, start the quiz, and verify single choice, true/false, and multi-select answering, feedback, next, results, and back to the lesson.
- [x] 5.3 Verify an empty response, 404, and a stopped server with retry; check dark mode and screen-reader roles for options, selected state, progress, and correctness text.
- [x] 5.4 Run `openspec validate add-quiz-flow --strict` and resolve any warnings.

## Workflow follow-up

- Archive the change after Android verification and review are complete.
- Verify the quiz screen on iOS in the Xcode follow-up; this change writes shared UI only.
- A later change can persist quiz results or add the Review screen once the backend exposes a submission endpoint.
