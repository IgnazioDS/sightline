# Sightline spike results (17 Dec 2026)

Host: Mac with 16 GB RAM, PICO Emulator 6.3.1 (AVD `Sightline_Dev`), PICO Spatial SDK 6.3.4, AGP 8.13.2, Kotlin 2.1.20.
Test app: `com.example.sightline`. The spike code was not kept in any repo; the results below come from logs and screenshots.
Evidence: kept outside this repo.

## Summary

| # | Assumption from the plan | Result | Evidence |
|---|---|---|---|
| 1 | Head position readable each frame | **Works.** `HMDTrackingProvider` returns `SUCCESS` in a Mixed stage. Position updates at about 60–70 Hz. | logcat `SightlineSpike: head ...` |
| 2 | Head can be moved in the emulator | **Works**, via `pico-cli camera move --intent-json` with a `move` step. The CLI injects an HMD pose stream (`injectHMDStream`). A 0.8 m right move took the head from (0, 1.65, 0) to (0.69, 1.65, 0.40) in 3 s, the 30° turn applied earlier shifted the direction. `pico-cli camera reset` restores the head. `camera move --horizontal` alone changes orientation, not logged position. | logcat, `cam2.json` |
| 3 | Hand pinch select fires | **Not usable.** `HandTrackingProvider` starts (needs `com.picovr.permission.HAND_TRACKING`, granted with `adb shell pm grant`). Hand joints arrive, but `pinchValue` stays 0.0 in the emulator. | logcat `hands state=...` |
| 4 | Select or gaze-pinch on an object | **Works.** `pico-cli emulator input tap --source eye_hand --x 0.5 --y 0.57 --hold-ms 250` gives `kind=GazePinch` on an `InteractableComponent` sphere. A default 80 ms tap did **not** register; the 250 ms hold did. | logcat `tap at ... kind=GazePinch` |
| 5 | Passthrough (Mixed) visible | **Shows the emulator's own virtual room**, not the Mac's camera. Screenshot `01-smoketest-spatial.png`. The real-room claim does not hold on this emulator. | screenshots 01, 02 |
| 6 | Line meshes or boxes at 60 fps | Spatial FPS reported 60 for the probe scene (`debug.sprt.fps.log=1`). Scene load is a single sphere, so this is weak evidence for the full level. | logcat `Spatial FPS:60` |
| 7 | Code-generated sound | **Accepted by AudioTrack**: 39,690 samples written, state INITIALIZED. Audibility **not verified** (no audio capture here). | logcat `audio state=1 written=39690` |
| 8 | Shard drift stays inside the threshold | Checked by unit tests (`DriftTest`): drift alone moves an exact solution by at most 0.075 m. | `app/src/test/...` |
| 9 | Stage-style `Mixed` is required | Stage launch metadata accepted; `Full` not tested. | manifest |

## Measurements

- Host memory during the emulator run: about 15 GB of 16 GB used, 167 MB unused, 5.7 GB compressed (`top -l 1`). The emulator process (`PICO Emulator`) had about 1.17 GB RSS. The Mac was under memory pressure, and this is the main constraint on running the emulator with other work open.
- App process (spike, idle scene): `dumpsys meminfo` TOTAL PSS 121.7 MB, RSS 361.8 MB, native heap 24 MB.
- Frame rate: `Spatial FPS:60` reported once per second for the app container, across about 70 samples.
- Emulator start: the `emulator start` command finished; the AVD was online within the first minute of checks (boot times were not timed exactly).

## Facts learned about the SDK (checked in the jars, not assumed)

- `com.pico.spatial.tracking.hmd.HMDTrackingProvider`: `start()`, `stop()`, `dataFlow`, `latestData`; `HMDPose.position` / `rotation`. Confirmed, but docs say Full Space only. Mixed stage works in the emulator.
- Hand tracking needs a runtime permission `com.picovr.permission.HAND_TRACKING`. The app must request it on a real device. This spike only grants it with `adb`.
- Select input for objects: `Modifier.pointerInput { detectSpatialTapGesture(context, null) { tap -> ... } }`, with `CollisionComponent` + `InteractableComponent` on the entity. Tap value gives `interactionKind` and `targetEntity`.
- Primitives: `MeshResource.createSphere(radius)`, `ShapeResource.createSphere(radius)`, `PhysicallyBasedMaterial.create(BlendingMode.OPAQUE)`, `Material.setBaseColor(Color4)`.
- `PhysicsMaterialResource()` with no arguments is what the samples use.

## Decisions for level 1

1. Head input: read `HMDTrackingProvider` position every frame. The rule uses only head position, as in the plan.
2. Select input: gaze-pinch on the lock glyph (an `InteractableComponent` disc). The hand-pinch value is not used.
3. Background: keep the Mixed stage. Do not claim the real room in the pitch; the emulator shows its own room.
4. Sound: `AudioTrack` MODE_STATIC with generated PCM. Audible check still needed on a real device.
5. Head moves in tests: use `pico-cli camera move --intent-json` with `move` steps, and `camera reset` between runs.

## Open items

- Real-device checks are not possible here: HMD and hand tracking on a PICO headset, and audibility.
- The permission request for `HAND_TRACKING` is not implemented in-app yet. Level 1 does not need hands.
- Stage style `Full` and volumetric containers were not tested.
