# Notices and third-party material

Sightline's own code, art and generated sounds are under the MIT licence (see `LICENSE`).

## Art

- The bird and fish outlines (`domain/Bird.kt`, `domain/Fish.kt`) are original geometry written for this project.
- The launcher icon and the 3D icon layers (`app/src/main/res/drawable/icon_3d_*.png`,
  `ic_launcher_foreground.png`, `mipmap-xxxhdpi/ic_spatial_launcher.png`) are original. They are rendered from
  the bird outline in `domain/Bird.kt` by `tools/render_icons.py`, which uses only the Python standard library.
- In v0.1.0 these files were PICO template icons (Apache-2.0 samples by PICO). v0.2.0 replaces them. The
  v0.1.0 release APK still contains the template icons, so this notice applies to the source and to v0.2.0.

## Configuration

- `app/src/main/res/values/drawables_3d.xml` lists the icon files for the 3D icon feature. It is a short
  configuration file that names Sightline's own icons.

## Sounds and fonts

- Sounds are generated in code (`audio/Tone.kt`). No audio files are bundled.
- No fonts or photographs are bundled.

## Dependencies

- Gradle, the Android SDK, and the Kotlin and PICO Spatial SDK libraries are used under their own licences.
