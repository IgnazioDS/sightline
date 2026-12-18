# Sightline

Sightline is a native Kotlin app for the PICO Spatial SDK. Two pictures hang in your room, but their pieces float
as scattered shards. A picture only assembles at one spot: walk to the marker on the floor, face the picture, and
the shards line up. Pinch the picture to lock it, then pinch again to move on.

Built for the PICO Space Program contest. The code, tests and docs were written with Claude Code (Claude Haiku 5.5);
see [docs/ai-tools-used.md](docs/ai-tools-used.md).

![Picture 1 armed: all 17 shards line up and the card says "Pinch to lock."](docs/screenshots/02-picture-1-armed.jpg)

## How to play

1. Launch facing the place where you want the bird. The first head pose after launch sets the room, so the
   bird wall appears straight ahead. The intro reads "Picture 1 of 2".
2. Walk to the marker on the floor. The card shows the distance; the dots show how many shards line up.
3. Face the picture (within 30 degrees). When all 17 shards line up, the card says "Pinch to lock."
4. Gaze at the picture and pinch. The bird turns solid gold and the card says "Sightline found."
5. Pinch the picture again to move on. Picture 2, the fish, hangs on your right: turn right, walk to its marker,
   and lock it the same way.
6. Pinch the solved picture again to play from picture 1.

![Picture 2 solved: the gold fish and "All 2 pictures found."](docs/screenshots/04-picture-2-solved.jpg)

## Try it in the PICO Emulator (about 2 minutes)

You need JDK 17, the Android SDK, the PICO CLI (`pico-cli`) and the PICO Emulator with the `Sightline_Dev` AVD.

```bash
./gradlew :app:assembleDebug
pico-cli app install app/build/outputs/apk/debug/app-debug.apk --replace
```

The route below was run on the emulator from the repository root. Each pinch is an eye-hand tap with the default
80 ms hold.

```bash
# Picture 1: the bird (reset first, so the launch pose is the room origin)
pico-cli camera reset
sleep 4                                                         # let the head settle at the origin
pico-cli app stop com.example.sightline
pico-cli app launch com.example.sightline
sleep 5                                                         # let the scene start
pico-cli camera move --intent-json @docs/emulator/bird-spot.json
pico-cli camera move --horizontal -22
pico-cli emulator input tap --source eye_hand --x 0.5 --y 0.5   # lock
sleep 2
pico-cli emulator input tap --source eye_hand --x 0.5 --y 0.5   # continue to picture 2

# Picture 2: the fish (reset returns the head to the room origin; the room does not move)
pico-cli camera reset
sleep 4
pico-cli camera move --intent-json @docs/emulator/fish-spot.json
pico-cli camera move --horizontal 90
pico-cli emulator input tap --source eye_hand --x 0.5 --y 0.5   # lock
sleep 2
pico-cli emulator input tap --source eye_hand --x 0.5 --y 0.5   # continue to picture 1
```

Troubleshooting:

- "0 of 17 shards lined up" at the bird spot means the room was set while the head was away from the origin.
  Run `pico-cli camera reset` before `pico-cli app launch`.
- The card buttons (Restart, Next picture, Play again) sit below eye height, where emulator gaze input cannot reach
  them. Pinch the picture instead; the card names the next pinch in each state.
- After a controller tap the input mode stays on the controller. Restore it with
  `pico-cli emulator input mode eye_hand`.

## Build and test

```bash
./gradlew :app:testDebugUnitTest    # 121 JVM unit tests
./gradlew :app:assembleDebug
```

Gradle needs the PICO Spatial SDK 6.3.4 (see `gradle/libs.versions.toml`), from the PICO developer site.

## How it is built

- `domain/`: pure Kotlin geometry. Projection of a shard onto the wall from the eye, 12 cm alignment, ear-clipping
  triangulation, the bird and fish outlines (`Bird.kt`, `Fish.kt`), the two pictures (`Levels.kt`), room calibration
  from the first head pose (`Room.kt`), and the 30 degree facing rule (`Facing.kt`).
- `game/`: an immutable `GameState` and `reduce(state, event)`. Per-frame updates are in `Advance.kt`. The words on
  the card are in `Guide.kt` and `CardCopy.kt`. Feedback cues are in `Feedback.kt`. `EventInbox.kt` queues SDK
  callbacks for the frame loop.
- `platform/`: the PICO scene (`LevelScene.kt`), head pose from `HMDTrackingProvider` (`HeadPoseSource.kt`), and
  the piece meshes (`PieceMesh.kt`).
- `audio/`: generated tones (`Tone.kt`) and a bounded player that keeps at most eight live tracks (`CuePlayer.kt`).
- `ui/`: the Compose screen (`SightlineScreen.kt`), the 3D card (`CardPanel.kt`) and the progress dots
  (`ProgressPanel.kt`).

## Scope and limits

- The app uses the mixed-reality (passthrough) stage, not Full Space. The picture backdrop is 45 % transparent so the
  room shows through.
- Scene understanding (plane detection) is not used. The walls and spots are placed relative to the room origin.
- Hands are not an input yet. `HAND_TRACKING` is declared in the manifest, but the game uses gaze-pinch.
- Everything has been checked in the PICO Emulator only. Headset tracking, passthrough, pinch reliability and frame
  rate are not verified on hardware.
- Sound is generated in code. The emulator capture has no audio track, so the cues have not been heard in a recording.

Full verified and unverified list: [docs/status.md](docs/status.md).

## Docs

- [docs/status.md](docs/status.md): what is verified, what is not, and what changed since v0.2.0.
- [docs/ai-tools-used.md](docs/ai-tools-used.md): the AI tools and models used, for the contest disclosure.
- [docs/spike-results.md](docs/spike-results.md): early checks on head tracking, pinch, passthrough and sound (17 Dec).
- [NOTICE.md](NOTICE.md): where the art and other third-party material come from.

## Licence

MIT. See [LICENSE](LICENSE).
