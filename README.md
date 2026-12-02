# Photo Studio

Offline-first Android app for preparing high-quality photo references and building detailed prompts for external image-generation tools.

## Product principles
- No embedded AI model, paid API, account, backend, or cloud upload.
- Photos and session data stay on-device.
- A local prompt builder interprets speech-to-text or typed requests using dictionaries, rules, and clarification prompts.
- The external image model chooses the final poses and compositions; this app only gathers references and writes the brief.
- The user always decides whether to accept or retake a technically imperfect photo.

## First implementation
Native Android / Kotlin / Jetpack Compose. CameraX, Room, DataStore, local file export, and Android speech recognition fallback.

See [implementation plan](docs/IMPLEMENTATION_PLAN.md) and [architecture](docs/ARCHITECTURE.md).

## Build
Open this repository in Android Studio (Giraffe or newer) with JDK 17 and Android SDK 35. Sync Gradle and run the `app` configuration.

The initial MVP focuses on session planning, local prompt construction, reference checklist, session persistence, and export. Camera capture and on-device image-quality checks are being built in staged increments.
