# Proposal

## Why

The Topics screen is now backed by real catalogue data, but its cards are inert: the app cannot show what a topic contains or how far the user has progressed through its modules and lessons. The server already exposes `GET /topics/:id` with that tree, so this change makes the catalogue useful and establishes the screen that study and quiz flows will build on.

## What Changes

- Add `GET topics/{id}` to the existing `TopicsApi` and extend `TopicsRepository` with a one-shot `getTopic(id): Result<TopicDetail>`.
- Add detail DTOs (`TopicDetailDto`, `ModuleDto`, `LessonDto`) and domain models (`TopicDetail`, `TopicModule`, `Lesson`, `LessonStatus`), with tolerant status/date parsing and nullable mastery.
- Add a `TopicDetailViewModel` with loading, content, error, and not-found states plus retry, and register it in Koin with the topic id.
- Add a typed `TopicDetailRoute(topicId)` and destination; make `TopicCard` clickable and navigate from Topics to the detail screen.
- Build the Topic detail screen: back action, title and description, mastery/coverage summary, collapsible module sections, lesson rows with status, and loading/error/not-found states. The screen is read-only for now.
- Extract the existing progress bar into a reusable component so the list and detail screens share one implementation.
- Add tests for DTO mapping, API/repository behavior, ViewModel states, and the updated fake repository; add previews for content, loading, error, and not-found.
- Out of scope: the NestJS endpoint implementation, offline caching of topic detail, Study and Quiz screens, lesson navigation, quiz actions, authentication, search, and pagination.

## Capabilities

### New Capabilities

- `topic-detail`: how the app fetches a single topic's module/lesson tree over `GET /topics/:id` and presents its progress, hierarchy, and failure states.

### Modified Capabilities

- `topics`: selecting a topic card now opens that topic's detail destination instead of doing nothing.

## Impact

- Shared data: `feature/topics/data` gains detail DTOs, mapping, and the `getTopic` API/repository call; no Room schema change.
- Shared domain/presentation: new `TopicDetail` models, `TopicDetailViewModel`, `TopicDetailScreen`, and a shared progress bar; existing `TopicsScreen`/`TopicCard` gain tap handling.
- Navigation/DI: `TopicDetailRoute`, a new `composable` destination, and a Koin factory that receives the topic id.
- Tests: detail mapping, repository/API, ViewModel, and updated `FakeTopicsRepository`/DI coverage; Compose previews for the new states.
- External contract: the server returns `200` with the documented payload and `404` for an unknown topic id. The app treats the endpoint as an external contract; the server repository is unchanged.
- No new external dependencies.
