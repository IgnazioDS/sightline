# Sightline

A PICO Spatial SDK (Kotlin) game for the PICO Space Program. Floating shards only form a picture when you
stand in the right place. Find the spot, pinch to lock it, and the scattered pieces fill in as one bird.

## Level 1 (current)

- Stand anywhere, and the floating pieces drift. Walk and turn until all 17 pieces line up on the wall.
- Pinch (gaze-pinch on the picture) to lock the level.
- The picture settles into a solid gold bird and the card says "Sightline found."
- Restart returns to the start.

## Build and test

Requires JDK 17, the Android SDK and the PICO Spatial SDK 6.3.x (from the PICO developer site), and the
PICO CLI for emulator runs. Then:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

Install and run in the PICO Emulator with `pico-cli app install app/build/outputs/apk/debug/app-debug.apk --replace`
and `pico-cli app launch com.example.sightline`.

## Layout

- `domain/`: pure Kotlin geometry (projection, alignment, ear-clipping triangulation, the bird outline). Unit tested.
- `game/`: immutable game state, reducer, rules, feedback and card copy. Unit tested.
- `platform/`: PICO scene, custom raw meshes for the pieces, head pose source, sound.
- `ui/`: the Compose screen and the 3D card panel.

## Docs

- `docs/level1-status.md`: what works, what is verified and what is not.
- `docs/spike-results.md`: the early checks on head tracking, pinch, passthrough and sound.
- `docs/ai-tools-used.md`: AI tools used to build the project (for the contest disclosure).

## Licence

MIT. See `LICENSE`.
