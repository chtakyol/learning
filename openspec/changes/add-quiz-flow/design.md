# Design

## Context

See `proposal.md` for motivation and the `quiz` / `lesson-detail` deltas for the behavior contract.

Relevant existing state:

- `feature/topics` owns the catalogue, topic detail, and lesson detail, with shared presentation helpers in `feature/topics/presentation/common`.
- `AppNavHost` uses typed routes; Koin registers parameterized view models.
- `AppError.toUserMessage()` lives in the topics presentation package, and `BackButton`/`StatusState` live in `feature/topics/presentation/common`. A separate quiz feature should not depend on topics presentation, so those are promoted to shared UI packages.
- The app has no answer-submission endpoint, no quiz persistence, and no Room table for questions.
- The project still uses the Material 3 blue theme; the oxblood migration remains separate.

## Goals / Non-Goals

**Goals:**

- Introduce a feature slice that can grow into Review and persisted quiz results without reopening `feature/topics`.
- Keep the quiz state machine explicit and testable: load, answer, check, next, result.
- Reuse the app's error contract and visual language.
- Keep the lesson-to-quiz path typed and independent of quiz internals.

**Non-Goals:**

- A separate Review screen, answer history across sessions, or progress write-back.
- Server-side grading or submission.
- Randomization, timers, streaks, or gamified scoring.
- Caching questions or offline quiz.
- Changing lesson content rendering or the topic catalogue.

## Decisions

### 1. New `feature/quiz` slice with a feature Koin module

Add:

```
feature/quiz/
  data/
    QuestionDtos.kt
    QuestionMappers.kt
    DefaultQuizRepository.kt
    QuizApi.kt
  domain/
    Question.kt
    QuizRepository.kt
  di/QuizModule.kt
  presentation/quiz/
    QuizUiState.kt
    QuizViewModel.kt
    QuizScreen.kt
    QuizPreviews.kt
    components/
```

`QuizModule` registers `QuizApi`, `QuizRepository`, and the parameterized `QuizViewModel`; `appModules(config)` includes `quizModule`. The quiz feature depends only on core modules and shared UI, not on `feature/topics`.

**Why:** the quiz has its own endpoint, models, state machine, and future review concerns. Keeping it in `feature/topics` would make the topics slice own two unrelated sessions. A feature module also makes the dependency direction explicit.

**Alternative:** put quiz under `feature/topics/presentation/quiz` and reuse `TopicsApi`/`TopicsRepository`. Rejected because the question payload is not part of the topic resource and would couple unrelated screens.

### 2. Promote shared presentation helpers to `ui`

Move:

- `AppError.toUserMessage()` from `feature/topics/presentation/common/AppErrorMessages.kt` to `ui/AppErrorMessages.kt` (package `com.cihatakyol.learning.ui`).
- `BackButton` and `StatusState` from `feature/topics/presentation/common` to `ui/components/` (package `com.cihatakyol.learning.ui.components`).

Update topics and lesson imports. This is a package move with no behavior or copy change.

**Why:** both features need the same error text, back chevron, and centered status scaffold. Importing `feature.topics.presentation` from `feature.quiz` would invert the intended slice boundary.

**Alternative:** duplicate the helpers in quiz. Rejected because the retry/error UI and back affordance would drift.

### 3. Question DTOs, domain model, and mapping

DTOs mirror the payload:

- `QuestionSetDto(version, questions)`
- `QuestionDto(id, topicId, moduleId, lessonId, type, prompt, codeText, codeLanguage, explanation, source, sortOrder, options)`
- `QuestionOptionDto(id, label, isCorrect, sortOrder, explanation)`

Domain:

- `QuestionSet(version, questions)`
- `Question(id, type, prompt, codeText, codeLanguage, explanation, options)`
- `QuestionOption(id, label, isCorrect)`
- `QuestionType.SingleChoice | TrueFalse | MultiSelect`

Mapping sorts questions and options by ascending `sortOrder` (stable for ties), trims nothing, keeps nullable code fields, and maps `single_choice` → `SingleChoice`, `true_false` → `TrueFalse`, `multi_select` → `MultiSelect`. An unknown type maps to `SingleChoice` and is logged, so a new server type does not blank the quiz. Missing scalar fields default to safe values (`sortOrder = 0`, `isCorrect = false`, empty option lists) as elsewhere in the app.

The version is kept on `QuestionSet` for future caching/review but is not displayed.

### 4. Repository stays network-only

`QuizRepository.getQuestions(topicId, lessonId): Result<QuestionSet>` calls `GET questions/{topicId}/{lessonId}` through `QuizApi`, logs unknown types, and uses the shared `runCatchingAppSuspend` / `AppError` contract. No Room table or cache is introduced.

**Why:** the payload is small, changes with seed content, and the quiz is a live session. Caching would need invalidation and answer-version rules the specs do not require.

### 5. Explicit quiz state machine

`QuizUiState`:

- `Loading`
- `Empty`
- `NotFound`
- `Error(message)`
- `InProgress(questions, index, selectedOptionIds, checked, answerCorrect, correctCount)`
- `Results(correctCount, total)`

`QuizViewModel(topicId, lessonId, repository)` loads in `init { retry() }`; retry keeps the active-job guard. Unlike the read-only detail screens, the quiz has user events, so a single `MutableStateFlow<QuizUiState>` is the natural fit rather than deriving everything from combine.

Events:

- `selectOption(optionId)`: ignored unless `InProgress` and not checked. Single/true-false replace the selection; multi-select toggles the option. Unknown option ids are ignored.
- `checkAnswer()`: requires a non-empty selection and an unchecked question. Single/true-false are correct when the one selected option is correct. Multi-select is correct only when the selected set exactly equals the correct set. It sets `checked`, `answerCorrect`, and increments `correctCount` on a correct answer.
- `next()`: requires checked. Advances to the next question with empty selection and cleared feedback, or emits `Results(correctCount, total)` after the last question.
- `retry()`: reloads from `Loading`.

An empty successful response yields `Empty`. HTTP 404 yields `NotFound`; other failures use the shared message mapping. Because there is no submission endpoint, `Results` is local to the session and leaving the screen discards it.

### 6. Quiz screen composition

`QuizScreen(topicId, lessonId, onBack)` obtains the ViewModel with `koinViewModel(parameters = { parametersOf(topicId, lessonId) })`.

In progress:

1. Top row: shared back button and `Question X of N` text, plus a thin progress indicator.
2. Prompt as a heading.
3. Optional code block: monospace, `surfaceContainerLow` surface, language label, preserved line breaks, horizontal scroll.
4. Options as full-width selectable rows. Single/true-false use radio semantics; multi-select uses checkbox semantics. The row shows the label and a selection indicator.
5. After checking: a text feedback block (`Correct` / `Not quite`), correct options marked with a text/icon marker, and the question explanation in a quiet callout. Option interactions are disabled.
6. Bottom action: `Check` (disabled without a selection), then `Next`, or `See results` on the last question.

Results: a centered score `correct / total` with a short label and a `Back to lesson` action. No confetti, timer, or streak.

Loading, empty, not-found, and error reuse the shared `StatusState`; empty offers back, error offers retry, not-found offers back.

Accessibility: selectable options expose role and selected state, feedback states correctness in text, and the position `X of N` is plain text. Correctness is never color-only.

### 7. Lesson CTA, route, and navigation

`LessonDetailScreen` (and `LessonDetailContent`) gains `onStartQuiz: (topicId, lessonId) -> Unit`. The content body becomes a column with the scrollable lesson content and a bottom action area. The CTA label is `Quiz me · N questions` using the existing singular/plural helper; it is hidden when `questionCount == 0`.

The action area uses the navigation-bar inset so it stays above the system gesture area. The CTA does not fetch questions itself; navigation owns that.

Add `@Serializable data class QuizRoute(val topicId: String, val lessonId: String)`. `AppNavHost` registers it and calls `QuizScreen` with `popBackStack()` as back. The lesson destination navigates with the lesson's own `topicId` and `id`, so the quiz is independent of how the lesson was reached.

Koin registers `viewModel { (topicId: String, lessonId: String) -> QuizViewModel(...) }`; the screen passes `parametersOf(topicId, lessonId)`.

### 8. Tests and documentation

- `QuestionMappersTest`: full payload, sort order, optional code fields, unknown type fallback, missing options, version.
- `DefaultQuizRepositoryTest`: success, HTTP 404, network failure, request path contains both ids.
- `QuizViewModelTest`: loading, first question, empty, 404, error, retry, single-choice replacement, multi-select toggle, check locking, correct/incorrect scoring, multi-select exact match, next resets, final score, concurrent retry guard.
- Extend a quiz fake repository for the tests.
- Previews: single-choice question, multi-select question with code, correct feedback, incorrect feedback, results, loading, empty, error.
- README: endpoint, route, local scoring, no persistence, and the new feature package.

## Risks / Trade-offs

- **Correct answers are in the client payload** → acceptable for a personal, unauthenticated learning app; server-side grading is a future change if needed.
- **No progress write-back** → finishing a quiz does not change lesson status or mastery. Documented as out of scope; a later mutation endpoint can persist results.
- **Lesson question count and fetched questions may disagree** → the CTA uses the lesson's count, while the session uses the fetched set; the progress text always uses the actual set size.
- **Unrecognized question types** → fall back to single choice and log; a future type can be added without a crash.
- **Multi-select scoring is exact-match** → users must select all correct options and no incorrect ones; the feedback identifies the correct set.
- **Moving shared UI/error helpers touches topics** → verify topic-detail and lesson-detail previews, tests, and emulator behavior after the move.
- **Long code/prompt content on small screens** → use a lazy/scrollable body and horizontal code scroll; the bottom action stays reachable.

## Migration Plan

1. Move `toUserMessage`, `BackButton`, and `StatusState` to `ui`; verify topics and lesson tests/build.
2. Add quiz DTOs/domain/mapping, API, repository, and DI; verify repository and mapper tests.
3. Add the quiz state machine and tests.
4. Build the quiz screen, previews, route, and navigation.
5. Add the lesson CTA and thread the callback through navigation.
6. Update the README, run the full test/build suite, then verify the quiz flow, empty/404/error, scoring, and dark mode on the emulator.
7. Rollback is reverting the change; no database or external state changes.
