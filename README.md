# GameVision

[![CI](https://github.com/AlejandroEscapa/GameVisionTFM/actions/workflows/ci.yml/badge.svg)](https://github.com/AlejandroEscapa/GameVisionTFM/actions/workflows/ci.yml)

Android app to keep track of your video game library: what you are playing, what is next, hours, ratings and reviews. It suggests what to play based on the time you have, and lets you follow other players and see their activity.

Written in Kotlin with Jetpack Compose. The interface is in Spanish.

| Game page | Library, dark theme |
|---|---|
| <img src="docs/plan/re-anclaje-2026-10/nuevo-03-ficha.jpg" width="240" alt="Game page for Stardew Valley with its rating, release date and genres"> | <img src="docs/plan/re-anclaje-2026-10/nuevo-06-biblioteca-oscura.jpg" width="240" alt="Library in dark theme showing the games being played"> |

*Screenshots from an earlier build of version 2. The navigation bar and the library have been redesigned since.*

## Background

The first version (January–February 2025) was my Master's final project at Tokio School and was graded 9/10. I rebuilt and extended the app from September 2026 on; most of what is described below belongs to that second stage. [The state of the original version](docs/previous-repo-state.md) is documented for comparison (in Spanish, like the rest of the docs).

## What it does

- **Library:** seven statuses, playtime, ratings, reviews, favourites, a play diary and statistics.
- **What to play now:** ranks the games you are playing or have paused by time available, time left, favourite genres and mood, and explains each suggestion.
- **Yearly recap:** a summary of your year that you can share as an image.
- **Social:** follow players, activity feed, posts, likes, public and private lists, private profiles, blocking and reporting.
- **Discovery:** game search and details from RAWG, gaming news, and deals for wishlisted games.
- **Steam:** link an account and sync playtime.
- **Offline:** games and searches you have already opened stay available without a connection.
- **Accounts:** email and password or Google. Guests can browse news and search.

## How it is built

A single Gradle module (`:app`) following MVVM: Compose screens, Hilt view models exposing Kotlin flows, and repositories over Firestore, Room and Retrofit.

Good places to start reading:

| Topic | File |
|---|---|
| Recommendation logic, a pure function with no Android dependencies | [`RecommendationEngine.kt`](app/src/main/java/es/androidtfm/gamevision/data/library/RecommendationEngine.kt) |
| Offline game catalogue: a caching decorator over the RAWG client | [`CachedGameCatalog.kt`](app/src/main/java/es/androidtfm/gamevision/data/catalog/CachedGameCatalog.kt) |
| Follows, feed, likes and blocks | [`SocialRepository.kt`](app/src/main/java/es/androidtfm/gamevision/data/repository/SocialRepository.kt) |
| Access control: closed by default, owner checks by user ID | [`firestore.rules`](firebase/firestore.rules) |
| Proxy that keeps the Steam key out of the app (Cloudflare Worker) | [`steam-worker/src/index.js`](steam-worker/src/index.js) |

The reasons behind the main decisions are in the [architecture decision records](docs/metodologia/adr).

| Area | Technology |
|---|---|
| Language and UI | Kotlin 2.4, Jetpack Compose, Material 3, Navigation Compose |
| Injection and background work | Hilt, WorkManager |
| Data | Room, DataStore, Cloud Firestore |
| Network and images | Retrofit, kotlinx.serialization, Coil 3 |
| Firebase | Authentication, Firestore, Analytics, Crashlytics |
| Build | Gradle (Kotlin DSL), Android Gradle Plugin 9.4, min SDK 33, target SDK 36 |

Exact versions are in [`libs.versions.toml`](gradle/libs.versions.toml). External data comes from RAWG, NewsAPI, CheapShark and Steam. Game length estimates come from an unofficial HowLongToBeat client.

## Tests and CI

| What | Where | Command |
|---|---|---|
| Unit tests (205) | [`app/src/test`](app/src/test) | `./gradlew testDebugUnitTest` |
| Firestore security rules, on the local emulator | [`firebase-tests`](firebase-tests) | `cd firebase-tests && npm install && npm test` |
| Instrumented UI tests (10) | [`app/src/androidTest`](app/src/androidTest) | `./gradlew connectedDebugAndroidTest` |

[GitHub Actions](.github/workflows/ci.yml) runs the unit tests, a debug build and the rules tests on every pull request and push to `master`. Instrumented tests are started manually because they need a real Firebase project.

## Running it

You need JDK 17, the Android SDK (platform 37) and a device or emulator with Android 13 or later. The rules tests need JDK 21 and Node 22.

1. Create a Firebase project with an Android app whose package is `es.androidtfm.gamevision`, enable Authentication (email and Google) and Firestore, and save its `google-services.json` in `app/`. Then deploy the rules and indexes to it:

   ```bash
   npx firebase-tools deploy --only firestore:rules,firestore:indexes --project your-project-id
   ```

2. Add your keys to `local.properties`, which Git ignores:

   ```properties
   newsApiKey=your_newsapi_key
   rawgApiKey=your_rawg_key
   # Optional, only for Steam: URL of your own steam-worker deployment
   steamProxyUrl=https://your-worker.workers.dev
   ```

3. Build and install it:

   ```bash
   ./gradlew installDebug
   ```

## Status

Version 2.0.0, in active development. Home-screen widget, push notifications and tablet layouts are still pending. See the [roadmap](docs/roadmap/README.md).

## Author, citation and license

Alejandro Olivares Escapa · [GitHub](https://github.com/AlejandroEscapa) · [LinkedIn](https://linkedin.com/in/alejandro-olivares-escapa)

To cite the project, use [CITATION.cff](CITATION.cff).

All rights reserved. The code is public for portfolio and academic evaluation: you may read it and reference it with proper citation, but not copy, fork, modify, distribute or use it in other projects, or claim authorship. For licensing inquiries, contact me through GitHub or LinkedIn.
