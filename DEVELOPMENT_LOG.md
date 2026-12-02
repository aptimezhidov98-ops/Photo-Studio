# Development log

## 2026-12-02
- Added persistent multi-session metadata and app-private photo directories.
- Added CameraX capture with front/rear camera switching and runtime permission handling.
- Added import of existing photos from the Android photo picker and per-reference photo deletion.
- Persisted the free-text brief per session and added runtime microphone permission plus persistent voice-instructor preference.
- Added local advisory checks for source resolution, brightness/clipping, and approximate sharpness.
- Integrated session selection, per-session brief persistence, capture/replace, image previews, voice input, speech instructor, and ZIP export UI.
- ZIP includes only selected reference photos plus master prompt, manifest, and guide.
- Added deterministic quality-analysis unit tests and enabled test execution in CI.
- Physical-device verification is still required; camera behavior has not yet been verified on hardware.
