# Trailers Edition

A **pure client-side Minecraft mod** that recreates the look and feel of official Minecraft game
drop trailers: cinematic camera, polished animation, rich VFX, and a built-in shader pipeline
built on vanilla post-effect systems — no Iris or OptiFine required.

> **Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.**
>
> This mod is style-inspired only. It contains no footage, frames, music, textures, logos, or
> other assets from any official video. MIT licensed.

## Features

- **Cinematic mode** (F8): 2.39:1 letterbox, hidden HUD, damped camera, FOV multiplier, optional
  handheld shake and impact shake.
- **Keyframe paths**: record camera poses (pos/yaw/pitch/roll/FOV), Catmull-Rom or linear
  playback with speed and loop, save/load named paths.
- **Freecam dolly**: a virtual camera that glides along your view direction; your real player
  never moves from where it would in vanilla (client-side only, server-safe).
- **Shot templates**: `cliff_edge_reveal`, `underwater_drift`, `cave_descent`,
  `village_pull_back`, `nether_fly_through`, `orbit`, `dolly`, `crane`, `push_in`.
- **Built-in post pipeline** (no Iris/OptiFine): tonemap + color grade, vignette, soft bloom,
  trailer fog/haze, film grain, subtle chromatic aberration. Four quality tiers — Low, Medium,
  High, Cinematic — each backed by vanilla post-effect chains shipped in the jar. Automatic
  fallback: if a chain fails, it is disabled with a log entry and a toast, never a crash. Tier
  auto-drops if FPS stays below 25. The built-in chain disables itself when Iris-style shader mods
  are present.
- **Golden hour / blue hour**: warm and cool grade chains selected by world time.
- **Animation**: first-person hand sway with inertia, landing/hit camera shake, sprint FOV ease
  values, body-lean proxy. Every intensity slider is 0 = vanilla.
- **VFX**: dust motes in light, fireflies at night, cave dust, embers near lava, rain/thunder
  mist, landing dust — all vanilla particles, with a particle budget and culling.
- **Presets**: `epic_adventure`, `cozy_dawn`, `deep_dark`, `nether_fury`, `ocean_calm`,
  `vanilla_plus`. Import/export as JSON in `config/trailers_edition/presets/`.
- **Config screen** (F9): Camera / Shaders / Animation / VFX / Atmosphere / Presets with live
  sliders, tier selector, and toast confirmations. Config file:
  `config/trailers_edition.json`.

## Keybinds (own category, fully rebindable)

| Default | Action |
|---|---|
| F8 | Toggle cinematic mode |
| F9 | Open config screen |
| F10 | Toggle post effects |
| Keypad + | Record path point |
| Keypad Enter | Play/stop path |
| Keypad 0 | Toggle freecam dolly |

## Commands

```
/trailer path add|remove <n>|clear|play [speed] [loop]|stop|save <name>|load <name>
/trailer template <name>
/trailer preset <name>
/trailer cinematic on|off
/trailer freecam [faster|slower]
/trailer shot          # screenshot + camera metadata to screenshots/trailers_edition/
/trailer reload
/trailer list
```

## Supported versions

| Loader | Minecraft |
|---|---|
| Fabric (Fabric API required; Mod Menu optional) | 1.21.11, 26.1, 26.2, 26.3, 26.4 |
| NeoForge | 1.21.11, 26.1, 26.2, 26.3, 26.4 |

Java 21 for 1.21.11, Java 25 for 26.x. Built with Gradle 9.8 + Stonecutter (multi-version),
Loom (Fabric) and ModDevGradle (NeoForge).

## Install

1. Install Fabric Loader (with Fabric API) or NeoForge for your Minecraft version.
2. Drop the jar for your loader and version into `mods/`.
3. In game: F8 for cinematic mode, F9 for the config screen.

The mod is client-only and safe on any server; it changes no gameplay and sends no packets
beyond normal movement.

## Limitations

- AO, true depth of field, motion blur, and god rays are **not** in the shipped chains: vanilla
  post chains in these versions cannot be reliably fed depth/velocity/normal buffers from a mod
  without deeper pipeline work. See NOTES.md for details.
- Water reflections/foam and foliage sway are not implemented (core-shader territory, deferred).
- Custom particle textures are not shipped; VFX uses vanilla particles.
- Per-pass toggles support one disabled pass at a time (shipped chain variants).
- No audio: only original/CC0 audio would be acceptable, and none is bundled.

## Development

```
gradle wrapper --gradle-version 9.8.0   # wrapper jar is not committed
./gradlew build                          # builds the current stonecutter version
```

Source layout: `common/` (loader-agnostic, vanilla classes only, mixins), `fabric/`,
`neoforge/`, `versions/<mc>-<loader>/` (per-target properties), `docs/` (style guide +
reference map). NOTES.md records every decision and the honest test status.

## License

MIT — see [LICENSE](LICENSE).
