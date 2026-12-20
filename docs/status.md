# Sightline v0.4.0: status (20 Dec 2026)

Two pictures, pinch to continue, facing, on-screen guidance, and a head pose read in the scene's own frame with the
pictures fitted to the player's eye height. Unit tests: 131 JVM tests, 0 failures, 0 errors
(`./gradlew :app:testDebugUnitTest`, counted from the JUnit XML reports). Device: PICO Emulator, AVD `Sightline_Dev`,
PICO Spatial SDK 6.3.4.

## Verified in the PICO Emulator

| Behaviour | Result |
|---|---|
| Clean install (uninstall, install, first launch), then the README route: bird armed 17 of 17 and locked, fish armed 10 of 10 and locked | Verified |
| Camera moved to the bird marker one second after launch: still armed at the designed spot | Verified |
| Launch while standing somewhere else: the pictures are laid out around the launch position | Verified |
| Eye height: the emulator eye (1.87 m) lifts the pictures 0.22 m; the game sees the eye at 1.65 m | Verified (log) |
| Eye-hand pinch on the picture, after the gaze settles; controller ray pinch on the picture | Verified |
| Pinch to continue from picture 1 → picture 2, and from picture 2 → picture 1 | Verified |
| Cue tracks play as game sound (`USAGE_GAME`), no audio errors in the log | Verified (`dumpsys audio`) |
| Progress dots and card text readable in captures | Verified (screenshots in `docs/screenshots/`) |

## Verified by unit tests

Domain geometry (projection, alignment, triangulation, drift, placement, eye-height fit, the tracker-origin guard,
quaternions, facing), game rules (reducer, pinch-to-continue, advance, guidance copy, card copy, feedback cues, event
inbox, levels), and the bounded audio ring. Pinches within one second of a solve are ignored by the reducer, so the
solving pinch cannot skip a picture.

## Not verified

- Real headset: tracking, passthrough, pinch reliability, comfort, frame rate. A system re-centre on a headset has
  not been tried; reading the head in the scene's frame should keep the game and the pictures together.
- Direct hand pinch (touching the picture). It goes through the same tap handler, but the emulator cannot produce it.
- The Restart, Next picture and Play again buttons. In the emulator, neither an eye-hand tap nor a controller tap
  aimed at them registered. The pinch flow covers Next picture and Play again; Restart has no pinch equivalent.
- Sound heard. The cue tracks play, but the emulator capture has no audio track.
- Memory and frame rate. Not profiled.
- Platform code (`LevelScene`, `HeadPoseSource`, `SightlineScreen`) has no unit tests; it was checked on the emulator.
- Mesh and material handles. Entities are destroyed when the picture changes, but the mesh and material handles are
  not explicitly released; the SDK release call has not been verified on a device.

## Design limits

- Mixed-reality (passthrough) stage, not Full Space. The picture backdrop is 45 % transparent.
- No scene understanding. Pictures and markers are laid out around the launch position.
- Alignment tolerance 12 cm. Facing tolerance 30 degrees.
- Two pictures only.

## Changes since v0.3.0

- **The head pose is read in the scene's own frame.** v0.3.0 read it in the tracking frame and mapped it with a
  calibration taken from the first pose. That had three faults, all seen in the emulator:
  - The tracker reports exactly the origin before its first real sample. When the first frame saw it, the game put
    the eye 1.87 m too high for the whole session ("0 of 17 shards lined up" until a relaunch). Seen on clean
    installs. The origin sample is now skipped (`isTrackedPosition`).
  - The pictures are drawn in the scene's frame, which the system places 0.26 m from the tracking origin. So when
    v0.3.0 said "lined up", the eye was about 0.3 m from the true viewpoint, and the shards looked broken up. Now the
    head is converted through the scene's origin entity, so "lined up" in the game is lined up on screen.
  - The calibration levelled the eye height in the game but not in the picture. A player taller or shorter than the
    designed 1.65 m eye could arm a picture that did not line up for them. Now the backdrop, shards and panels are
    lifted by the player's eye height minus 1.65 m, and the game subtracts the same lift; the floor marker stays on
    the floor.
- Restart now also measures the eye height again, so a start made sitting down or mid-step can be fixed in place.
  The picture stays where it is until the next head pose sets the new height, so it does not jump for a frame.
- A code review agent reviewed this change. It found no critical or high issues; its two medium points were handled:
  the one-frame jump on Restart (fixed, above) and an unbounded lift from a bad first sample (non-finite positions
  are now rejected; the height itself is not range-checked, for the reason given in `domain/Room.kt`).
- The emulator spot routes (`docs/emulator/`) walk to the markers as the scene places them, and the README route
  waits for the emulator's gaze to settle before each pinch. A one-line status log shows the eye and the lift.
- The armed screenshots in `docs/screenshots/` (02, 05) are new captures of v0.4.0.
- Version 0.4.0 (`versionCode` 4). The v0.3.0 APK is unchanged.

## Changes in v0.3.0 (since v0.2.0)

Two pictures (`domain/Levels.kt`), pinch to continue, the 30 degree facing rule, guidance on the card, a miss cue,
bigger card text, eight live audio tracks at most, and the emulator routes and screenshots.

## Earlier evidence

An earlier 30-second emulator walkthrough of the one-picture build is on YouTube:
https://youtu.be/FdRW0ES1WVA
The v0.3.0 walkthrough: https://youtu.be/evfIyMkL2wg
