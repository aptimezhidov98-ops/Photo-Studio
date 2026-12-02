# Architecture

## Product boundary
Photo Studio prepares identity references and a generation brief. It does not generate images and does not call an AI service.

## Modules
- Session brief: free text and structured choices.
- Local language interpreter: phrase dictionary, synonyms, intent slots, conflict detection, clarification prompts.
- Prompt composer: deterministic templates with identity-preservation constraints.
- Reference capture: guided reference checklist and CameraX capture.
- Quality review: local bitmap metrics for dimensions, brightness, clipped pixels, and Laplacian sharpness; advisory only.
- Session storage: SharedPreferences metadata plus app-private per-session image directories.
- Export: Android document picker writes ZIP containing selected originals, master prompt, manifest, and guide.
- Voice: Android system speech recognizer for input and Android TextToSpeech for instructor playback.

## Privacy
No account, analytics SDK, cloud sync, remote inference, or upload. Photos remain in app-private storage unless the user explicitly exports them. Android speech recognition may use the system provider and may require network depending on device configuration; typed input is always available.

## Important product rule
Pose selection for final generated photos belongs to the external image model. The app asks for identity reference coverage, not a prescribed final pose sequence.

## Quality review limitations
Sharpness and exposure checks are heuristic indicators, not a professional image-quality certification. They cannot reliably judge aesthetics, facial expression, likeness, or whether the image is compositionally useful. Warnings never prevent saving or exporting a selected image.
