# Tasks

## 1. Dependencies and platform configuration

- [x] 1.1 Add `kotlinx-datetime` to `libs.versions.toml` and the `shared` module dependencies. Verify `./kotlin build -p android` resolves it.
- [x] 1.2 Add the Android `INTERNET` permission and a network-security config permitting cleartext for `10.0.2.2` and `localhost` only, referenced from the application tag. Verify `./kotlin build -p android` succeeds and the manifest merge keeps the config.

## 2. Data layer

- [x] 2.1 Add `TopicDto`, `CoverageDto`, and mappers to `Topic`/`TopicEntity` covering null mastery, valid and invalid ISO dates, and coverage fields. Verify unit tests for each mapping case pass.
- [x] 2.2 Add `TopicEntity`, `TopicDao` (observe by `sortIndex`, transactional `replaceAll`), and bump `AppDatabase` to version 2 with destructive fallback. Verify `./kotlin build -p android` regenerates the Room implementation and `schemas@android` version 2.
- [x] 2.3 Add `TopicsApi` (`GET topics`) and `TopicsRepository` (`observeTopics`, `refresh` with full-snapshot replace). Verify MockEngine tests cover success, HTTP failure, and empty response, with a fake DAO recording the replaced snapshot.

## 3. Presentation

- [x] 3.1 Register the API, DAO, repository, `SyncTopicsUseCase`, and `TopicsViewModel` in Koin; implement the use case's single-flight refresh and the cached-first ViewModel state handling with retry. Verify use-case tests cover concurrent refresh (one request) and ViewModel tests cover loading, content-before-refresh, refresh failure with cache, failure without cache, and retry using a fake repository.
- [x] 3.2 Build the Topics UI: summary header with counts and drawn bar icon, topic cards with mastery/coverage bars and last-studied labels, and the refresh-error banner. Verify previews render and both null-mastery and populated cards are covered.
- [x] 3.3 Add `TopicsRoute`, make it the navigation start destination, and delete `HomeRoute`/`HomeScreen`. Verify `./kotlin build -p android` succeeds and no Home references remain (`grep`).
- [x] 3.4 Document the topics flow (endpoint, cache-first behavior, schema) in `../../../../README`. Verify the documented build/test commands still run as written.

## 4. Verification

- [x] 4.1 Run `./kotlin build -p android` and `./kotlin test -p android`; confirm all tests pass and the schema file shows version 2.
- [x] 4.2 Serve the documented payload from the backend at `:3000` (exposed to the emulator via `adb reverse` with a temporary `local.properties` override because the emulator could not reach `10.0.2.2` here), launch the app, and confirm the header shows `3 topics · 14 questions` with the cards in payload order.
- [x] 4.3 Remove the reverse/override and relaunch: the cached catalogue still renders immediately and the refresh-failure banner appears. Verified light and dark appearance and that no Home content appears.

## Workflow follow-up

- Review with `openspec validate add-topics-screen --strict`.
- Archive after implementation and verification.
- iOS Topic rendering is compiled and verified in the Xcode follow-up.
