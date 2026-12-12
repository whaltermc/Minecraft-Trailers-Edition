# Changelog

All notable changes to Trailers Edition.
Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.

## Unreleased

- FIXED: post chains rewritten for the actual 1.21.11/26.x post-effect format (the previous
  format never loaded, so the built-in look was not applied at all).
- Depth-based depth-of-field and distance fog on 1.21.11-26.2 (depth buffer is not reachable in
  26.3/26.4 chains yet); horizon haze elsewhere.
- Plug and play: cinematic tier, letterbox + hidden HUD, boosted VFX/atmosphere all default on;
  F8 toggles cinematic mode.
- Random trailer-style emote beats (swing / look-at / crouch flash) during cinematic mode and
  path playback, toggle in config.
- Original procedurally-drawn environment textures: soft trailer-style sun, moon phases, softer
  rain and snow (version-stable vanilla slots; no Mojang art copied).

- Reworked the post-process look into a filmic composite: real thresholded bloom, anamorphic
  streak, S-curve contrast, saturation, teal/gold split toning, horizon haze, filmic vignette,
  edge chromatic aberration, animated grain.
- Shader pass toggles in the config screen now actually change the applied chain (all pass
  combinations are generated per tier and grading variant).

## 0.1.0 (2026-12-12)

Initial development release.

### Build status
- All 10 loader x version targets (1.21.11, 26.1, 26.2, 26.3, 26.4 x Fabric/NeoForge) compile
  with Gradle 9.8.0 / Loom 1.19.7 / ModDevGradle 2.0.150 / Stonecutter 0.10.1 and produce jars
  (copied to `dist/`, gitignored).
- runClient smoke testing has not been performed (no display/GPU in the build sandbox); see
  NOTES.md section 6 for the open runtime checklist.

### Added
- Stonecutter multi-version, multi-loader build skeleton: Fabric + NeoForge for
  Minecraft 1.21.11, 26.1, 26.2, 26.3, 26.4 (10 build targets, Java 21/25).
- Config system (`config/trailers_edition.json`) with Camera/Shaders/Animation/VFX/Atmosphere/
  Performance sections, toast confirmations, and a two-column vanilla config screen.
- Six built-in presets with JSON import/export.
- Cinematic mode: letterbox (default 2.39:1), HUD hide, camera damping, FOV multiplier,
  handheld shake.
- Keyframe camera paths: record/remove/clear/play/loop/save/load with Catmull-Rom or linear
  interpolation and shortest-arc yaw blending.
- Freecam dolly rig that never moves the real player.
- Nine shot templates (cliff-edge reveal, underwater drift, cave descent, village pull-back,
  Nether fly-through, orbit, dolly, crane, push-in).
- `/trailer` client command tree (path, template, preset, cinematic, freecam, shot, reload, list)
  on both loaders.
- Keybind category with six rebindable defaults (F8/F9/F10, keypad +, Enter, 0).
- Built-in post-effect pipeline on vanilla post chains: custom composite shader (tonemap, grade,
  vignette, bloom, fog haze, grain, chromatic aberration), four quality tiers, per-feature
  variants, golden/blue hour switching by world time.
- Fallbacks: chain failure disables the pipeline with a log + toast; Iris-like detection disables
  the built-in chain; FPS-based auto tier drop.
- Animation: first-person hand sway with inertia (mixin on Fabric, RenderHandEvent on NeoForge),
  landing/hit camera shake with dust particles.
- VFX: ambient dust motes, night fireflies, cave dust, lava embers, rain/thunder mist, all
  vanilla particles behind a particle budget.
- Documentation: STYLE_GUIDE.md and REFERENCE_MAP.md (style-only reference research, verified vs
  unverified), README, NOTES (decisions + honest test status).

### Known gaps
- AO, true DoF, motion blur, god rays, water reflections, foliage sway: deferred (see NOTES.md §4).
- Nothing is compile- or runtime-verified yet (no JDK/Gradle in the build sandbox); see NOTES.md §6
  for the first-build checklist.
