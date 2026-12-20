# Sightline

Sightline is a native Kotlin app for the PICO Spatial SDK. Two pictures hang in your room, but their pieces float
as scattered shards. A picture only assembles at one spot: walk to the marker on the floor, face the picture, and
the shards line up. Pinch the picture to lock it, then pinch again to move on.

Built for the PICO Space Program contest. The code, tests and docs were written with Claude Code (Claude Haiku 5.5
up to v0.3.0; Claude Opus 5.5 for the v0.4.0 fix); see [docs/ai-tools-used.md](docs/ai-tools-used.md).

![Picture 1 armed: all 17 shards line up and the card says "Pinch to lock."](docs/screenshots/02-picture-1-armed.jpg)

## How to play

1. Launch where you want to play, facing the way you want the bird. The pictures are laid out around you at launch
   and raised or lowered to your eye height. The intro reads "Picture 1 of 2".
2. Walk to the marker on the floor. The card shows the distance; the dots show how many shards line up.
3. Face the picture (within 30 degrees). When all 17 shards line up, the card says "Pinch to lock."
4. Gaze at the picture and pinch, or point a controller ray at it and select. The bird turns solid gold and the
   card says "Sightline found."
5. Pinch the picture again to move on. Picture 2, the fish, hangs on your right: turn right, walk to its marker,
   and lock it the same way.
6. Pinch the solved picture again to play from picture 1.

![Picture 2 armed: from its marker, the 10 fish shards line up into the fish and the card says "Pinch to lock."](docs/screenshots/05-picture-2-armed.jpg)

## Try it in the PICO Emulator (about 2 minutes)

You need JDK 17, the Android SDK, the PICO CLI (`pico-cli`) and the PICO Emulator with the `Sightline_Dev` AVD.

```bash
./gradlew :app:assembleDebug
pico-cli app install app/build/outputs/apk/debug/app-debug.apk --replace
```

The route below was run on the emulator from the repository root, on a clean install. Each pinch is an eye-hand tap
with the default 80 ms hold. The camera moves walk to each floor marker; the pauses before each pinch matter, because
the emulator's gaze needs a few seconds to settle after a camera move before an eye-hand pinch lands.

```bash
# Picture 1: the bird (reset first, so the pictures are laid out around the start)
pico-cli camera reset
sleep 4                                                         # let the head settle at the start
pico-cli app stop com.example.sightline
pico-cli app launch com.example.sightline
sleep 5                                                         # let the scene start
pico-cli camera move --intent-json @docs/emulator/bird-spot.json
pico-cli camera move --horizontal -22
pico-cli emulator input mode eye_hand
sleep 6                                                         # let the gaze settle on the picture
pico-cli emulator input tap --source eye_hand --x 0.5 --y 0.5   # lock
sleep 3
pico-cli emulator input tap --source eye_hand --x 0.5 --y 0.5   # continue to picture 2

# Picture 2: the fish (reset returns the head to the start; the pictures do not move)
pico-cli camera reset
sleep 4
pico-cli camera move --intent-json @docs/emulator/fish-spot.json
pico-cli camera move --horizontal 90
pico-cli emulator input mode eye_hand
sleep 6
pico-cli emulator input tap --source eye_hand --x 0.5 --y 0.5   # lock
sleep 3
pico-cli emulator input tap --source eye_hand --x 0.5 --y 0.5   # continue to picture 1
```

`adb logcat -s SightlineScreen` prints one line a second, for example
`picture=1 phase=ARMED aligned=17 facing=true eye=(0.80, 1.65, -0.20) lift=0.22`: `eye` is where the game sees your
eye, and `lift` is how far the pictures were raised to your eye height (the emulator's eye is 1.87 m, so 0.22 m).

Troubleshooting:

- A pinch that does nothing usually came too soon after a camera move: wait a few seconds and pinch again. A
  controller ray works too: `pico-cli emulator input tap --source controller --hand right --x 0.5 --y 0.5`.
- After a controller tap, or after a camera move with `--screenshot`, eye-hand input may be off. Restore it with
  `pico-cli emulator input mode eye_hand`.
- The pinch only lands when the view centre is on the picture. A camera move with `--screenshot` can swing the view;
  repeat the spot move and the `--horizontal` turn.
- The card buttons (Restart, Next picture, Play again) sit below the picture. In the emulator, neither an eye-hand
  tap nor a controller tap aimed at them registered in our runs. Pinch the picture instead; the card names the next
  pinch in each state.

## Build and test

```bash
./gradlew :app:testDebugUnitTest    # 131 JVM unit tests
./gradlew :app:assembleDebug
```

Gradle needs the PICO Spatial SDK 6.3.4 (see `gradle/libs.versions.toml`), from the PICO developer site.

## How it is built

- `domain/`: pure Kotlin geometry. Projection of a shard onto the wall from the eye, 12 cm alignment, ear-clipping
  triangulation, the bird and fish outlines (`Bird.kt`, `Fish.kt`), the two pictures (`Levels.kt`), the fit to the
  player's eye height (`Room.kt`), and the 30 degree facing rule (`Facing.kt`).
- `game/`: an immutable `GameState` and `reduce(state, event)`. Per-frame updates are in `Advance.kt`. The words on
  the card are in `Guide.kt` and `CardCopy.kt`. Feedback cues are in `Feedback.kt`. `EventInbox.kt` queues SDK
  callbacks for the frame loop.
- `platform/`: the PICO scene (`LevelScene.kt`), the head pose from `HMDTrackingProvider` converted into the scene's
  own frame through its origin entity (`HeadPoseSource.kt`), and the piece meshes (`PieceMesh.kt`). Because the game
  reads the head in the frame the pictures are drawn in, "lined up" in the game is lined up on screen.
- `audio/`: generated tones (`Tone.kt`) and a bounded player that keeps at most eight live tracks (`CuePlayer.kt`).
- `ui/`: the Compose screen (`SightlineScreen.kt`), the 3D card (`CardPanel.kt`) and the progress dots
  (`ProgressPanel.kt`).

## Scope and limits

- The app uses the mixed-reality (passthrough) stage, not Full Space. The picture backdrop is 45 % transparent so the
  room shows through.
- Scene understanding (plane detection) is not used. The pictures and markers are laid out around where you launch.
- Input is a pinch on the picture. Gaze with a hand pinch, and a controller ray, both work in the emulator. A direct
  hand pinch (touching the picture) goes through the same handler but cannot be tested in the emulator.
- Everything has been checked in the PICO Emulator only. Headset tracking, passthrough, pinch reliability and frame
  rate are not verified on hardware.
- Sound is generated in code. In the emulator the cue tracks play as game sound with no audio errors, but the
  emulator capture has no audio track, so the cues have not been heard in a recording.

Full verified and unverified list: [docs/status.md](docs/status.md).

## Docs

- [docs/status.md](docs/status.md): what is verified, what is not, and what changed since v0.2.0.
- [docs/ai-tools-used.md](docs/ai-tools-used.md): the AI tools and models used, for the contest disclosure.
- [docs/spike-results.md](docs/spike-results.md): early checks on head tracking, pinch, passthrough and sound (17 Dec).
- [NOTICE.md](NOTICE.md): where the art and other third-party material come from.

## Licence

MIT. See [LICENSE](LICENSE).
