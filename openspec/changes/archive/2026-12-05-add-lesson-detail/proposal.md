# Proposal

## Why

Topic detail now lists a topic's modules and lessons, but lessons are still inert: the app cannot show the lesson content that study and quiz flows depend on. The server already exposes `GET /lessons/:id` with the lesson body and its topic/module context, so this change turns a lesson row into a readable lesson screen and completes the read path from catalogue to lesson content.

## What Changes

- Add `GET lessons/{id}` to the feature's API and extend the repository with a one-shot `getLesson(id): Result<LessonDetail>`.
- Add lesson detail DTOs and a domain model for the lesson body, topic/module context, question count, progress timestamps, and status.
- Add a small Markdown subset renderer for `contentMd`: headings, paragraphs, bold/italic/inline code, lists, fenced code blocks, and blockquotes. Blockquotes that begin with `Mental model:` or `Gotcha:` render as labeled callouts; other blockquotes render as quotes.
- Add a `LessonDetailViewModel` with loading, content, error, and not-found states plus retry, and register it in Koin with the lesson id.
- Add a typed `LessonDetailRoute(lessonId)` and destination. Make topic-detail lesson rows selectable so they open that lesson.
- Build the Lesson detail screen: back action, topic/module breadcrumb, title, question-count meta line, rendered content, and loading/error/not-found states. The screen is read-only.
- Add tests for DTO mapping, API/repository behavior, ViewModel states, and the Markdown parser; add previews for content, loading, error, and not-found.
- Out of scope: the NestJS endpoint implementation, offline caching of lessons, the Quiz screen and its CTA, lesson progress mutation, per-lesson study actions, a full CommonMark implementation, syntax highlighting, authentication, search, and pagination.

## Capabilities

### New Capabilities

- `lesson-detail`: how the app fetches one lesson's body over `GET /lessons/:id` and presents its context, Markdown content, and failure states.

### Modified Capabilities

- `topic-detail`: lesson rows become selectable and open the lesson destination for that lesson's identifier.

## Impact

- Shared data: `feature/topics/data` gains lesson detail DTOs, mapping, and a `getLesson` API/repository call; no Room schema change.
- Shared domain/presentation: a `LessonDetail` model and a `presentation/lesson` package with the ViewModel, screen, renderer, components, and previews.
- Navigation/DI: a `LessonDetailRoute`, a new `composable` destination, and a Koin factory that receives the lesson id; topic-detail lesson rows gain a click handler.
- Tests: lesson mapping, repository/API, ViewModel, and Markdown parser tests; previews for the new states.
- External contract: the server returns `200` with the documented payload and `404` for an unknown lesson id. The app treats the endpoint as an external contract; the server repository is unchanged.
- No new external dependencies: the Markdown subset is implemented in the shared module.
