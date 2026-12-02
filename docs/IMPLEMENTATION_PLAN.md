# Implementation plan

## MVP milestones
1. Session brief, local prompt builder, reference checklist — implemented.
2. Persistent sessions and image capture with CameraX — implemented in the current development branch; verify on physical devices.
3. On-device quality checks (resolution, brightness, clipping, approximate sharpness) — implemented as advisory heuristics.
4. Voice instruction mode and speech-to-text fallback — basic system speech recognizer and TextToSpeech switch implemented.
5. ZIP export with originals, MASTER_PROMPT.txt, PHOTO_MANIFEST.txt, and guide — implemented; selected references are exported.
6. Profile library and adaptive phrase dictionary expansion — remaining work.

## Acceptance criteria
- Core planning and prompt creation work offline.
- No network permission is requested by the app.
- A low-quality photo can still be accepted by the user.
- Every requested style/wardrobe/mood is represented in the generated prompt.
- The final prompt explicitly delegates creative pose and composition selection to the external image model.
- Session state and photos remain local between app launches.
- ZIP export is initiated only by the user and writes to a destination they choose.

## Verification
GitHub Actions runs local unit tests and assembles a debug APK. Camera, speech provider behavior, lifecycle recovery, and ZIP export must also be exercised on a physical Android device.
