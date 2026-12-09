# Proposal

## Why

The lesson screen now presents the material, but a lesson ends with no way to test recall. The server exposes `GET /questions/:topicId/:lessonId` with the lesson's questions and options, so this change adds the Quiz step to the Topics → Study → Quiz → Review loop.

## What Changes

- Add a new `feature/quiz` slice with its own DTOs, domain models, API (`GET questions/{topicId}/{lessonId}`), repository, ViewModel, and Compose screen.
- Support the payload's `single_choice`, `true_false`, and `multi_select` questions, preserve `sortOrder`, render optional code text, and carry explanations for feedback.
- Build a one-question-at-a-time session: select an answer, check it, see correctness plus the explanation, then move next. The final step shows the score.
- Add a typed `QuizRoute(topicId, lessonId)` and destination.
- Add a bottom `Quiz me · N questions` CTA to the lesson screen when the lesson has questions; it opens the quiz for that lesson.
- Add not-found, empty, and recoverable-error states with retry, plus loading and results previews.
- Add tests for DTO mapping, API/repository behavior, scoring, and the ViewModel state machine.
- Out of scope: a separate Review screen, submitting answers to the server, persisting quiz results or lesson progress, the NestJS endpoint, randomization, timers, offline quiz, and auth.

## Capabilities

### New Capabilities

- `quiz`: how the app loads a lesson's questions and runs a locally scored, one-question-at-a-time quiz session.

### Modified Capabilities

- `lesson-detail`: the lesson screen gains a quiz entry action when the lesson has questions.

## Impact

- New `shared/src/feature/quiz` slice with data, domain, presentation, and DI registrations.
- Shared navigation: a `QuizRoute` destination and lesson-to-quiz navigation.
- Lesson detail: a bottom CTA and an `onStartQuiz` callback threaded through the screen.
- Tests: quiz DTO mapping, repository/API, scoring, and ViewModel tests.
- External contract: the server returns `200` with the documented question set and `404` for an unknown topic/lesson pair. Answer correctness is evaluated on the client because the app has no submission endpoint.
- No Room schema change and no new dependencies.
