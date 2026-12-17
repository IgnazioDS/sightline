# Sightline level 1: status (17 Dec 2026)

Works in the PICO Emulator 6.3.1 (AVD `Sightline_Dev`):
- Head position read from `HMDTrackingProvider` each frame.
- Head moved with `pico-cli camera move --intent-json` (move steps).
- Shards float with drift, align with the wall figure, turn warm when aligned, and the ARMED state is reached.
- Gaze-pinch on a shard (`pico-cli emulator input tap --source eye_hand --hold-ms 250`) locks the level; shards settle to the wall in gold.
- Unit tests: 46 JVM tests pass (`./gradlew :app:testDebugUnitTest`).

Not verified:
- Card text and the Restart button are not visible in the captures (the emulator UI dump failed), so their rendering is unchecked.
- Audio is accepted by AudioTrack but not heard.
- Frame rate: the emulator reports 60 fps for the spatial container; the full scene was not profiled separately.
- Real headset behaviour (HMD tracking, pinch, passthrough) is untested.

Known design limits:
- Head orientation is ignored by the rule; only position counts.
- The "real room" passthrough is the emulator's virtual room.
