# Architecture

## Product boundary
Photo Studio prepares references and a generation brief. It does not generate images and does not call an AI service.

## Modules
- Session brief: free text and structured choices.
- Local language interpreter: phrase dictionary, synonyms, intent slots, conflict detection, clarification prompts.
- Prompt composer: deterministic templates with identity-preservation constraints.
- Reference capture: guided reference checklist and CameraX capture.
- Quality review: local image metrics; advisory only. The user can always keep a frame.
- Session storage: local app-private files and metadata.
- Export: ZIP containing selected originals, prompt, manifest, and a visual guide.

## Privacy
No account, analytics SDK, cloud sync, remote inference, or upload. Android speech recognition may use the system provider and may require network depending on device configuration; typed input is always available.

## Important product rule
Pose selection for the final generated photos belongs to the external image model. The app asks for identity reference coverage, not a prescribed final pose sequence.
