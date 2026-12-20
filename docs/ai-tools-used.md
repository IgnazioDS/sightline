# AI tools used (PICO Space Program disclosure)

- **Claude Code** (Anthropic), run from the Claude desktop app. Model **Claude Haiku 5.5** up to v0.3.0 and for the
  first v0.4.0 emulator checks (clean install, sound, input); **Claude Opus 5.5** for the rest of v0.4.0. Used to
  write the Kotlin code, the unit tests, the icon renderer (`tools/render_icons.py`), the emulator camera routes and
  these docs. For v0.4.0 it also ran the emulator checks that found the head-pose faults described in
  [status.md](status.md), and read the PICO SDK's class signatures to find the coordinate conversion the fix uses.
- **Claude review agents**, started from Claude Code, reviewed the code, the PICO API usage, the contest rules and
  the walkthrough. Their findings and what was done about each are in [status.md](status.md).
- **PICO CLI** (`pico-cli`), used from the shell with Claude Code: app install and launch, camera moves, input taps,
  captures and log checks. It is the PICO Space Program's developer tool, not an AI service.
- **Walkthrough video narration** uses the macOS system voice (`say`). It is not generative AI and is not part of the
  app. The video was edited with ffmpeg.
- No other AI service or model was used for the code, art, sound or text in the app.
- **Art.** The bird and fish outlines are original geometry written in code (`domain/Bird.kt`, `domain/Fish.kt`).
  The launcher and 3D icon layers are rendered by `tools/render_icons.py`, which uses only the Python standard
  library. No stock images, fonts or models are bundled.
- **Sound.** The tones are synthesised in code (`audio/Tone.kt`). No audio files are bundled.
- The project owner directed the work, approved each round and is responsible for the submission.
