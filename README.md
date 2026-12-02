# Photo Studio

Offline-first Android app for preparing high-quality photo references and building detailed prompts for external image-generation tools.

## Product principles
- No embedded AI model, paid API, account, backend, analytics, or cloud upload.
- Photos and session data stay on-device in app-private storage.
- Local prompt builder uses dictionaries and deterministic rules; speech input uses the Android system recognizer when available.
- External image model chooses final poses and compositions.
- Quality warnings are advisory. The user can keep any photo.

## Current functionality
- Create, switch between, resume, and delete photo sessions.
- Describe the desired photo session and build/copy a prompt.
- Select reference shots and capture them in the app using CameraX.
- Preview captured photos, retake/replace them, delete individual images, or import existing photos from the gallery.
- Persist session progress and photo paths locally.
- Run local technical checks for image resolution, brightness, clipping, and approximate sharpness.
- Export selected references with the prompt, manifest, and guide into a ZIP using Android's document picker.

## Build
Android / Kotlin / Jetpack Compose, JDK 17, Android SDK 35. GitHub Actions runs unit tests and assembles a debug APK.

## Privacy and limitations
The app does not upload photos or call an AI API. The system speech recognizer may depend on the Android speech provider and its offline language-pack availability. Quality metrics are heuristic and cannot assess aesthetic suitability or reliably detect every face/framing issue.
