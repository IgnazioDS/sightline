# Sightline level 1: status (18 Dec 2026)

Works in the PICO Emulator 6.3.1 (AVD `Sightline_Dev`):
- Head position read from `HMDTrackingProvider` each frame.
- Head moved with `pico-cli camera move --intent-json` (move steps).
- The picture is a bird in flight, cut into 17 flat triangle pieces (`domain/Polygon.kt`, `domain/Bird.kt`).
  From the solution spot the pieces join edge to edge; from the start they are scattered fragments.
- Aligned pieces brighten (captured: "5 of 17 shards lined up" with the aligned pieces bright).
- Gaze-pinch anywhere on the picture (the dark backdrop is interactable) locks the level; the pieces settle
  onto the wall as one solid gold bird.
- Card text and the Restart button render in 3D (an `AttachmentPanel` under the picture), visible in captures.
- Unit tests: 70 JVM tests in 15 suites pass (`./gradlew :app:testDebugUnitTest`). The projection tests check
  that every corner of every piece lands on its wall position from the solution eye, and that every piece is
  misaligned from the start eye.

Captures (kept outside this repo):
- `13-v3-start-scattered.png`: start position, fragments, "0 of 17".
- `19-v3-halfway-partial.png`: partway, "5 of 17 shards lined up".
- `18-v3-solved.png`: solved, gold bird, "Sightline found.", Restart visible.
- `superseded-before-picture-fix/`: earlier attempts, kept for reference only.

Not verified:
- Walkthrough video (30 s, emulator): kept outside this repo; upload to YouTube before submitting.
- Audio is accepted by AudioTrack but not heard.
- Frame rate and memory for the full picture scene were not profiled separately.
- Real headset behaviour (HMD tracking, pinch, passthrough) is untested.
- Pinch needs the head turned toward the wall (about 22 degrees from the solution spot), as the gaze centre
  must land on the picture.

Review (adversarial, two reviewers plus verification):
- Latent, not triggered by level 1: `slotWorldPosition` ignores `plane.axis`, so an `Axis.X` wall would be
  placed wrongly. Level 1 uses `Axis.Z` only. Left unchanged.

Known design limits:
- Head orientation is ignored by the rule; only position counts.
- The "real room" passthrough is the emulator's virtual room.
- The alignment tolerance is 12 cm, so a near-miss shows the picture with thin gaps before the pinch.
