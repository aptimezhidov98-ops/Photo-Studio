# Implementation plan

## MVP milestones
1. Session brief, local prompt builder, reference checklist.
2. Persistent sessions and image capture with CameraX.
3. On-device quality checks (sharpness, exposure, clipping, orientation, face presence where supported).
4. Voice instruction mode and speech-to-text fallback.
5. ZIP export with originals, MASTER_PROMPT.txt, PHOTO_MANIFEST.txt, and guide.
6. Profile library and adaptive phrase dictionary expansion.

## Acceptance criteria
- Core planning and prompt creation work offline.
- No network permission is requested by the app.
- A low-quality photo can still be accepted by the user.
- Every requested style/wardrobe/mood is represented in the generated prompt.
- The final prompt explicitly delegates creative pose and composition selection to the external image model.
