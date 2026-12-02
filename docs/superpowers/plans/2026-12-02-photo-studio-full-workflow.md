# Photo Studio Capture and Session Workflow Implementation Plan

> **For agentic workers:** Follow the repository's AI_DEVELOPMENT_RULES.md and use Superpowers, TDD, systematic debugging, and verification.

**Goal:** Turn the existing prompt/checklist prototype into an offline Android workflow for persistent photo sessions, camera capture, advisory quality checks, and ZIP export.

**Architecture:** Keep the existing Compose app and prompt builder. Add focused local components: a session repository using app-private files and SharedPreferences metadata, CameraX capture, deterministic bitmap quality metrics, and document-provider ZIP export. No server, embedded AI, account, analytics, or photo upload.

**Tech Stack:** Kotlin, Jetpack Compose, CameraX, Android SharedPreferences/JSON, Android Bitmap APIs, ZIP streams, Android document picker.

**Spec:** `docs/ARCHITECTURE.md` and `docs/IMPLEMENTATION_PLAN.md`.

## Global Constraints
- Android minSdk 26, JDK 17, compile/target SDK 35.
- Photos and session data remain on-device unless the user explicitly exports them.
- Quality warnings are advisory; never block acceptance.
- Final pose/composition selection remains delegated to the external image model.
- Preserve the existing prompt builder and avoid unnecessary dependencies.

## Review Focus
- Camera permission denied or unavailable: show a useful fallback without crashing.
- App recreation: session metadata and captured photos remain available.
- Corrupt or missing photo: skip safely and explain in manifest.
- Low-light, overexposed, or blurred photo: warn but allow acceptance.
- Export destination cancelled or unavailable: retain session and show no false success.

---

### Task 1: Persistent session domain and storage

**Files:**
- Create `app/src/main/java/com/photostudio/app/SessionRepository.kt`
- Test pure session/quality logic where practical.

- [ ] Persist sessions, reference selection, captured photo paths, timestamps, and active session ID in app-private storage.
- [ ] Keep image files under app-private files directory, separated by session ID.
- [ ] Support create, rename, delete, update-shot, and load-all operations.
- [ ] Verify with Android build and unit tests.

### Task 2: Camera capture

**Files:**
- Create `CameraCapture.kt`
- Modify `AndroidManifest.xml`, `app/build.gradle.kts`, and Compose UI.

- [ ] Add CameraX preview and still capture.
- [ ] Request camera permission at runtime and handle denial/no camera.
- [ ] Save each image into the active session and associate it with the selected reference.
- [ ] Show captured image preview with retake/replace actions.

### Task 3: Local technical quality review

**Files:**
- Create `PhotoQualityAnalyzer.kt`
- Add unit tests for deterministic thresholds/metrics.

- [ ] Analyze image dimensions, luminance/exposure, clipping, and Laplacian sharpness locally.
- [ ] Return advisory warnings, not pass/fail gates.
- [ ] Let the user keep any image regardless of score.

### Task 4: Session UI and persistence integration

**Files:**
- Modify `PhotoStudioApp.kt`.

- [ ] Add session list, create/resume/delete flows.
- [ ] Display progress per reference and thumbnails for captured shots.
- [ ] Launch camera for each selected reference.
- [ ] Persist checklist and session state across process restarts.

### Task 5: ZIP export

**Files:**
- Create `SessionExporter.kt`
- Modify `PhotoStudioApp.kt`.

- [ ] Use Android document picker for user-selected ZIP destination.
- [ ] Include selected reference photos, MASTER_PROMPT.txt, PHOTO_MANIFEST.txt, and a readable GUIDE.txt.
- [ ] Include metadata and quality warnings; do not silently omit unavailable photos.
- [ ] Verify export stream handling and build.

### Task 6: Voice assistance and documentation

**Files:**
- Modify `PhotoStudioApp.kt`, `README.md`, `docs/ARCHITECTURE.md`, `docs/IMPLEMENTATION_PLAN.md`.
- Create `DEVELOPMENT_LOG.md` and `TODO.md`.

- [ ] Add speech-to-text through Android system recognizer with typed-input fallback and graceful offline/provider errors.
- [ ] Add text-to-speech instructor mode and settings toggle.
- [ ] Document privacy, current limitations, build and test status.
- [ ] Run full GitHub Actions build and unit tests; inspect APK artifact.
