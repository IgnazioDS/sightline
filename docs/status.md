# Sightline v0.3.0: status (18 Dec 2026)

Two pictures, pinch to continue, facing and room calibration, on-screen guidance, and a narrated walkthrough (local
copy). Unit tests: 121 JVM tests, 0 failures, 0 errors (`./gradlew :app:testDebugUnitTest`, counted from the JUnit XML
reports). Device: PICO Emulator, AVD `Sightline_Dev`, PICO Spatial SDK 6.3.4.

## Verified in the PICO Emulator

| Behaviour | Result |
|---|---|
| Head pose read every frame from `HMDTrackingProvider` | Verified |
| First head pose after launch sets the room origin; `camera reset` before launch keeps the room aligned | Verified |
| Picture 1: intro, searching, armed at 17 of 17 while facing, gaze-pinch lock → solved | Verified |
| Pinch to continue from picture 1 → picture 2 (searching) | Verified |
| Picture 2 after `camera reset`: armed at 10 of 10 while facing; gaze-pinch lock → solved | Verified |
| Pinch to continue from picture 2 → picture 1 (intro) | Verified |
| Progress dots and card text readable in captures | Verified (screenshots in `docs/screenshots/`) |

The emulator route in the README was run from the repository root on this build.

## Verified by unit tests

Domain geometry (projection, alignment, triangulation, drift, placement, room calibration, quaternions, facing),
game rules (reducer, pinch-to-continue, advance, guidance copy, card copy, feedback cues, event inbox, levels),
and the bounded audio ring. Pinches within one second of a solve are ignored by the reducer, so the solving pinch
cannot skip a picture.

## Not verified

- Real headset: tracking, passthrough, pinch reliability, comfort, frame rate.
- Hand pinch. `HAND_TRACKING` is declared, but the game reads gaze-pinch only.
- The Restart, Next picture and Play again buttons. They sit below eye height, where emulator gaze input cannot reach
  them. The pinch flow covers the same actions.
- Sound. The cues are generated in code, but the emulator capture has no audio track, so they have not been heard in
  a recording.
- Memory and frame rate. Not profiled.
- Platform code (`LevelScene`, `HeadPoseSource`, `SightlineScreen`) has no unit tests; it was checked on the emulator.
- Mesh and material handles. Entities are destroyed when the picture changes, but the mesh and material handles are
  not explicitly released; the SDK release call has not been verified on a device.

## Design limits

- Mixed-reality (passthrough) stage, not Full Space. The picture backdrop is 45 % transparent.
- No scene understanding. Walls and spots are in room coordinates relative to the first head pose.
- Alignment tolerance 12 cm. Facing tolerance 30 degrees.
- Two pictures only.

## Changes since v0.2.0

- One picture became two: `domain/Levels.kt` holds the bird and the fish, and each picture is data (wall, shards,
  marker spot).
- Pinch to continue from a solved picture; the last picture wraps to the first.
- Room calibration from the first head pose, instead of fixed tracking coordinates.
- Facing rule: the picture only arms while you face it within 30 degrees.
- Guidance on the card: the distance to the marker, the dots, "Pinch to lock" and "Pinch to continue" hints, and a
  six-second intro.
- A miss cue for a rejected pinch, and bigger card and progress text for headset viewing.
- Audio tracks are bounded to eight live tracks.
- Version 0.3.0 (`versionCode` 3). The v0.2.0 APK is unchanged.
- Camera routes for the emulator (`docs/emulator/`), and screenshots (`docs/screenshots/`).

## Earlier evidence

An earlier 30-second emulator walkthrough of the one-picture build is on YouTube:
https://youtu.be/FdRW0ES1WVA
