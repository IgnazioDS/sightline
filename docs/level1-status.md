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
- Unit tests: 75 JVM tests in 16 suites pass (`./gradlew :app:testDebugUnitTest`). The projection tests check
  that every corner of every piece lands on its wall position from the solution eye, and that every piece is
  misaligned from the start eye.

Captures (kept outside this repo):
- `13-v3-start-scattered.png`: start position, fragments, "0 of 17".
- `19-v3-halfway-partial.png`: partway, "5 of 17 shards lined up".
- `18-v3-solved.png`: solved, gold bird, "Sightline found.", Restart visible.
- `superseded-before-picture-fix/`: earlier attempts, kept for reference only.

Not verified:
- Walkthrough video (30 s, emulator): public on YouTube at https://youtu.be/FdRW0ES1WVA. The local copy is kept outside this repo.
- Audio is accepted by AudioTrack but not heard.
- Frame rate and memory for the full picture scene were not profiled separately.
- Real headset behaviour (HMD tracking, pinch, passthrough) is untested.
- Pinch needs the head turned toward the wall (about 22 degrees from the solution spot), as the gaze centre
  must land on the picture.
- The solution spot is 0.8 m right and 0.2 m forward of the start (`domain/Level1.kt`). The submitted testing
  instructions use these numbers; the exact emulator path to that spot was not re-run after the audit.

Review and audit:
- `slotWorldPosition` ignored `plane.axis`, so an `Axis.X` wall was placed wrongly. Fixed in `8ccc18b`, with
  `SlotWorldPositionTest` written first. Level 1 uses `Axis.Z` only, so the shipped level was never affected.
- Audio: `CuePlayer` kept every `AudioTrack` until the screen closed. It now keeps at most 8 live tracks
  (`BoundedRing`, tested) and releases the oldest. This change is in the repo but not in the v0.1.0 APK.
- `LevelScene.attach` now returns early if the scene is already built. It depends on PICO runtime types, so
  it has no unit test; it was checked by compiling only.
- The v0.1.0 APK's internal `versionName` was `1.0`. v0.2.0 sets `versionName` to `0.2.0`.
- The v0.1.0 APK used PICO template icons. v0.2.0 replaces them with original art (`tools/render_icons.py`). See `NOTICE.md`.

Known design limits:
- Head orientation is ignored by the rule; only position counts.
- The "real room" passthrough is the emulator's virtual room.
- The alignment tolerance is 12 cm, so a near-miss shows the picture with thin gaps before the pinch.
