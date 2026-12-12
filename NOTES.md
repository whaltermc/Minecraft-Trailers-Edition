# NOTES

Engineering notes, decisions, and honest status. Last updated: 2026-12-12.

## 0. Environment reality (read first)

First written before a toolchain existed; superseded by the build pass on 2026-12-12.

- **All 10 targets (5 MC versions x Fabric/NeoForge) now compile and produce jars** under a real
  toolchain: Gradle 9.8.0, JDK 25 (toolchain) + JDK 21 (1.21.11), Loom 1.19.7, ModDevGradle
  2.0.150, Stonecutter 0.10.1. `:target:build` passes for every target; jars are copied to `dist/`
  (gitignored).
- **runClient was still not possible** (no display/GPU in the sandbox). Runtime behavior — title
  screen, world load, mixin application, post chain load, toasts, FPS — remains unverified.
  Section 6's runtime items are still open; the compile items are done.
- Build-time memory constraint: ~4.2 GB cgroup limit. NeoForge 26.x/21.11 artifact generation
  (Vineflower decompile) needs ~3 GB heap and several minutes per version, cached afterwards in
  `~/.gradle/caches/neoformruntime`. When run inside a fat Gradle daemon, daemon + decompiler
  exceeded the cgroup limit and the decompile was killed. Workaround: `_JAVA_OPTIONS="-Xmx3000m"`,
  kill daemons, run `:target:createMinecraftArtifacts` standalone. `_JAVA_OPTIONS` overrides the
  daemon's own `-Xmx`, so the daemon cannot be shrunk below it while it is set.

## 1. Verified version table

Researched from official sources on 2026-12-12 (see docs/REFERENCE_MAP.md for URLs).

| MC version | Drop name | Release date | Java | Fabric API | NeoForge | Loader notes |
|---|---|---|---|---|---|---|
| 1.21.11 | Mounts of Mayhem | 2025-12-09 | 21 | 0.141.7+1.21.11 | 21.11.48 | last 1.x version; obfuscated. NeoForge version verified against maven.neoforged.net metadata (earlier `21.11.0-beta` guess was wrong) |
| 26.1 | Tiny Takeover | 2026-03-24 | 25 | 0.155.4+26.1.2 (for 26.1.2) | 26.1.2.130 | first year.drop version; **fully unobfuscated**; NeoForge version verified against maven metadata |
| 26.2 | Chaos Cubed | 2026-06-16 | 25 | placeholder resolved by build | 26.2.0.95 | NeoForge version verified against maven metadata |
| 26.3 | Wilderness Bound | 2026-09-15 | 25 | 0.167.0+26.3 | 26.3.0.119 | |
| 26.4 | Deep Freeze | 2026-12-08 | 25 | 0.169.3+26.4 | 26.4.0.21-beta | NeoForge 26.4 line still beta |

Toolchain (from Fabric blog for 26.4 + plugin registries):
- Gradle **9.8.0**, Fabric Loom **1.19.x**, Fabric Loader **0.20.1**, ModDevGradle **2.0.150**,
  Stonecutter **0.10.1** (`dev.kikugie.stonecutter`, repo `https://maven.kikugie.dev/releases`).
- Fabric API for 26.4 removed several registries (`BlockEntityRendererRegistry`,
  `EntityRendererRegistry`, `ArgumentTypeRegistry`, `PoiHelper`) — not used by this mod, but noted.
- Fabric API 0.167.0+ adds `KeyMappingHelper.registerKeyMapping(KeyMapping, KeyMappingContext)`;
  older versions use `KeyBindingHelper.registerKeyBinding(KeyMapping)`. Handled by stonecutter
  conditionals in `fabric/.../TrailersEditionFabric.java` (>=26.1 branch uses KeyMappingHelper with
  single-arg call — **verify the context overload is optional**).

## 2. Mapping decision

One naming scheme everywhere: **official Mojang names**.
- 1.21.11 (Fabric): `loom.officialMojangMappings()`.
- 26.x: jars are unobfuscated with Mojang's own names; no mappings layer needed (NeoForge always
  used them).
- Consequence: shared `common` code and mixins can use one set of names across all 10 targets.
- Risk: some Mojang names changed between 1.21.11 and 26.x (26.2 primer documents e.g.
  `LevelRenderer` constructor overhaul, `GpuFormat`, `BlendFactor`, uniform blocks). The mod only
  touches a small API surface (Camera, GameRenderer.getFov/render, HeldItemRenderer) — see
  section 6 checklist.

## 3. Architecture decisions

- **Stonecutter multi-version** with node names `<mc>-<loader>` (10 nodes). Loader dimension is
  carried by node name + `versions/<node>/gradle.properties` (`mc`, `loader`, `java`,
  `fabric_api_version`/`neoforge_version`). Stonecutter consts: `fabric`, `neoforge`,
  `unobfuscated` (>=26.1).
- **Shared `common` uses vanilla classes only** (no loader APIs), so the same mixin set works on
  both loaders. Loader entrypoints are thin and live in `fabric/` and `neoforge/`.
- **No config library**: config is Gson JSON at `config/trailers_edition.json`; paths saved under
  `config/trailers_edition/paths/<name>.json`; exported presets under
  `config/trailers_edition/presets/`.
- **Mixins, all `require = 0` + `defaultRequire: 0`**: any injection that fails to apply on some
  version degrades to a warning, never a crash. Camera/letterbox/FOV/hand-sway all have
  event-based or degraded fallbacks where possible (NeoForge camera angles via ViewportEvent would
  be an alternative; we kept the vanilla mixin approach cross-loader).
- **Post-effect pipeline**: vanilla post-chain system only (no Iris/OptiFine dependency). One
  custom composite program (`assets/trailers_edition/shaders/post/composite.*`) + 23 per-tier
  chain JSONs under `assets/trailers_edition/post_effect/` (4 tiers + per-feature-off variants +
  golden/blue-hour variants). Applied via reflection over the vanilla `GameRenderer` chain-loader
  method (`setPostEffect` / older `loadEffect`), so one jar-side code path covers 1.21.11 and 26.x
  without compile-time API risk.
- **Fallbacks**: chain load failure → log pass, permanently disable built-in chain for the
  session, toast the user; Iris-like mod detected → chain disabled + one-time toast; FPS < 25 for
  ~5 s → auto tier drop with toast.

## 4. Features: what is real, what is scaled back

Fully implemented (code complete, pending compile/runtime verification):
- Cinematic mode: letterbox (default 2.39), HUD hide via vanilla `options.hideGui` (with restore),
  damping/smoothing, FOV multiplier, handheld shake, impact camera shake.
- Keyframe paths: record (keypad + / `/trailer path add`), Catmull-Rom + linear sampling, yaw
  shortest-arc interpolation, play/stop/loop with speed, save/load JSON, clear/remove.
- Freecam as a "dolly rig": virtual camera glides along view direction; WASD/jump/sneak move the
  rig in place; speed via `/trailer freecam faster|slower` (keypad +/- were taken by record keys;
  adjust in config). The real player never teleports; server sees normal movement.
- Shot templates: cliff_edge_reveal, underwater_drift, cave_descent, village_pull_back,
  nether_fly_through, orbit, dolly, crane, push_in.
- Client commands: full `/trailer` tree (path/template/preset/cinematic/freecam/shot/reload/list),
  shared Brigadier builder parameterized per loader source type.
- Keybinds (own category): F8/F9/F10, keypad +, keypad Enter, keypad 0 — all rebindable.
- Config screen: two-column vanilla widget screen with live-value sliders/toggles, tier cycler,
  preset cycler; saves on close; toast/action-bar confirmations.
- Presets: 6 built-in JSONs + import/export; presets overlay onto defaults (missing keys keep
  defaults).
- Post pipeline: tier chains (Low: grade+vignette+light bloom; Medium: +fog; High/Cinematic:
  +grain+lens CA), ACES-ish tonemap inside composite; golden/blue-hour chain switching by world
  time; auto tier drop; Iris/Sodium/Oculus/Embeddium detection.
- Animation: hand sway with inertia (mixin + NeoForge RenderHandEvent), landing/hit camera shake,
  body lean math (camera-proxy only), underwater bob value (exposed; needs hook).
- VFX: ambient dust motes, fireflies at night, cave dust, ember rise near lava, rain/thunder mist,
  landing dust; all vanilla particle types; budget + spawn-rate sliders.

Scaled back or not feasible on vanilla post-chains (reasons):
- **AO, real depth-of-field, motion blur, god rays**: vanilla post chains in this era sample color
  targets; reliable depth/velocity/normal access from a mod-supplied chain JSON could not be
  verified for 1.21.11–26.4. Rather than ship chains that fail to load, these passes are not in
  the chain files; `Shaders.passes` keeps the keys so the config schema is forward-compatible.
- **Water reflections/foam, foliage sway**: core-shader territory with per-version GL differences
  (26.x uniform blocks); explicitly deferred (allowed by the brief's feasibility note).
- **Custom particle types/textures**: shipped VFX uses vanilla particle types only; custom
  `particles/` + `textures/` remain future work (needs datagen + per-version atlas checks).
- **Per-pass toggle granularity**: config pass toggles map to the shipped per-feature-off chain
  variants (single pass off at a time). Arbitrary combinations would require runtime-generated
  chain resources, which vanilla's ResourceManager cannot load from `config/`.
- **Handheld shake while a path plays**: intentionally disabled during path playback (paths carry
  their own roll/FOV; shake would fight the recorded intent).
- **Ambient audio**: none. Only original/CC0 audio would be acceptable; none was produced, so the
  feature is absent rather than half-done.

## 5. Known issues / risks

- Stonecutter 0.8 Kotlin DSL details (settings block shape, `stonecutter.const(...)`,
  central-script gating via `stonecutter.current.isActive`) are written from public template
  knowledge and **must be checked against the 0.8 wiki on first build**.
- The `plugins {}` + `apply(plugin = ...)` pattern in `build.gradle.kts` (Loom/MDG per loader) is
  the standard workaround for loader-conditional builds; if Loom's `officialMojangMappings()`
  accessor path differs (`the<LoomGradleExtensionAPI>()`), adjust to `extensions.getByType`.
- Mixin targets (`Camera.setup`, `GameRenderer.getFov`, `GameRenderer.render`,
  `HeldItemRenderer.renderHandsWithItems`) use name-only matching with `require = 0`; wrong
  signatures fail silently (feature no-ops) rather than crash — check the log line count on first
  run.
- Access widener/transformer for `Camera#setRotation(FF)`/`setPosition(DDD)`: AW namespace `named`
  assumed valid under mojmap; the NeoForge AT (`META-INF/accesstransformer.cfg`) is present but
  its named-member syntax must be validated against MDG 2.x on first build.
- Post chain JSON schema is the 1.21.2+ `post_effect` format. The 26.x schema (and whether
  `minecraft:post/blit` still exists / inputs renamed) is unverified; the GLSL guards the
  uniform-block rename (`ProjMat` → `Projection`) behind stonecutter conditions, but the JSON
  format differences for 26.x are **not** yet conditionally split — likely first thing to fix on
  26.x runs.
- `ShotMetadata` uses `registryAccess().lookupOrThrow(...)` (1.21.2+ API) and `Screenshot.grab`
  via defensive try/catch.
- `TrailersConfig.load()` merge logic round-trips through Gson; it works but is not elegant — a
  small refactor (per-section `fromJson` into fresh instances) would be cleaner.
- The wiki's Deep Freeze trailer row lists "December 8, 2028" — treated as a typo for 2026 and
  recorded as such in docs/REFERENCE_MAP.md.

## 6. First-build verification checklist (build half done 2026-12-12; runtime half still open)

Build-side results (real toolchain, Gradle 9.8.0 + Loom 1.19.7 + MDG 2.0.150 + Stonecutter 0.10.1):
- [x] `:target:build` passes for all 10 targets; jars in `dist/` (mod + sources jars).
- [x] Jar spot-checks: per-era mixin sets correct in every jar (1.21.11: Camera/GameRenderer/
  GuiLetterbox/ItemInHandRenderer; 26.1: +GuiExtractLetterbox; 26.2+: HudLetterbox; 26.3+:
  +GameRendererPost), per-era mixin jsons renamed to `trailers_edition.mixins.json`, only that
  config referenced by fabric.mod.json / neoforge.mods.toml (extra 26.x mixin jsons are inert in
  the 1.21.11 neoforge jar — cosmetic cleanup left open), access widener present in fabric jars,
  fabric.mod.json expands version + `minecraft >= 1.21.11`, mods.toml has CLIENT side and
  minecraft range.
- [x] Fabric 1.21.11 jar is remapped to intermediary and the mixin annotation strings were
  rewritten in place by Loom (no separate refmap file; modern Loom behavior).
- [x] NeoForge 1.21.11/26.x jars keep official names (NeoForge runs on mojmap; no remap needed).

Runtime-side (NOT verified — no display/GPU in the sandbox):
- [ ] Run client on 1.21.11 + 26.4 per loader; confirm mixins applied (search log for
  "trailers_edition"), `/trailer template orbit` plays, chain loads (log "Post chain applied"),
  toggle F8/F9/F10, force a chain failure and confirm the disable-and-continue toast.
- [ ] Keybind rebinding, config persistence across restart, particle budget effect, server/LAN join
  (mod is client-only; fabric.mod.json `environment: client`, mods.toml side CLIENT).
- [ ] FPS per tier vs vanilla (hardware, resolution, render distance). Not measurable here.

### 6a. Post-look rework, round 2 (root cause: chain format never loaded)

The round-1 rework was still invisible in game: the shipped chains used the pre-1.21.2 post-effect
format ("program"/"name"/"id", namespaced custom targets, separate program JSON + vertex shader)
while 1.21.11 AND 26.x both use the new format (vertex_shader/fragment_shader, sampler_name/target,
std140 UBO uniforms, plain target names, shared core screenquad/screentriangle vertex shaders).
The chains therefore failed to load and the fallback silently left vanilla rendering.

- Chains and the composite shader rewritten in the new format, verified against the vanilla
  post_effect/shaders assets extracted from the per-version jars.
- Per-era dialects handled with era resource override dirs (src/v263, src/v264), first in
  srcDirs order + DuplicatesStrategy.EXCLUDE on processResources/Jar/sourcesJar:
  - <=26.2: `core/screenquad` vertex shader, fragment without layout locations, and the
    `minecraft:main` **depth buffer bound via `use_depth_buffer: true`** (proven supported by
    vanilla transparency.json in these versions). Enables **depth-based DoF (center autofocus)**
    and **distance fog**.
  - 26.3: layout-location dialect (matches vanilla blit.fsh), screenquad, no depth input.
  - 26.4: screentriangle vertex shader, layout-location dialect, no depth input. Vanilla no
    longer ships any use_depth_buffer chain in 26.3/26.4; depth support there is unproven, so
    DoF/distance fog are disabled rather than risking a chain load failure. Revisit.
- Shader uniforms moved into a `TrailerConfig` std140 UBO; shader program JSON deleted (new
  format reads samplers/uniform blocks from GLSL).
- Blit pass always provides `BlitConfig.ColorModulate` explicitly.
- Plug-and-play defaults: shaders tier CINEMATIC, cinematic mode (letterbox + HUD hidden) ON,
  VFX/atmosphere strengths raised to the epic_adventure preset values. F8 still toggles
  cinematic mode off for normal play.
- New EmoteDirector (client tick): while cinematic mode or path playback is active it schedules
  random cosmetic beats - arm swing (SwingAnimation.DEFAULT on >=26.3), eased look-at toward the
  nearest entity (or a glance point), short crouch flash. Cosmetic only; disabled in config
  (Animation > Trailer emotes).

### 6a-2. Original environment textures

Shipped hand-generated (procedural, no tracing) replacements for version-stable vanilla
environment textures in the `minecraft` namespace: celestial/sun.png (soft warm glow disc),
celestial/moon/*.png (soft pale discs with phase terminators), rain.png (sparse soft
vertically-seamless streaks), snow.png (soft seamless dots). Particle sprite paths are NOT
version-stable (26.4 removed end_rod/small_flame pngs) - custom particle textures would need
per-version particle registration and were deferred. These are always-on (resource overrides
cannot be runtime-toggled); removing the files reverts to vanilla art.
The first playable build felt like "vanilla with a filter": the composite shader was a ±10% channel
tint, an 8-tap bloom, and a screen-corner haze. Reworked into an actual filmic composite:
soft-knee thresholded dual-scale bloom + an anamorphic horizontal highlight streak, an S-curve
contrast blend, saturation blend, luma-based split toning (teal shadows / gold highlights, pushed
by the golden/blue chain variants), horizon-weighted atmospheric haze, edge-only chromatic
aberration, filmic vignette with edge desaturation, and finer animated grain.
- Chain JSONs are generated for every pass combination per tier (2^n combos x
  base/golden/blue), so any set of config pass toggles resolves to a real chain asset
  (`<tier>_no_<pass1>_<pass2>[_golden|_blue].json`).
- The config pass toggles are now wired into chain selection (they previously were not:
  `disabledPass` was never set from config). Config keys `god_rays`, `ambient_occlusion`,
  `depth_of_field`, `motion_blur` remain no-ops - those passes are still deferred (section 4).
- New shader uniforms: `Contrast`, `Saturation`, `Flare`; defaults live in
  `shaders/post/composite.json`, per-tier values in the generated `post_effect/*.json`.

### 6b. Build-pass findings (stonecutter/loader gotchas actually hit)
- Stonecutter 0.10.1: the ACTIVE node (vcsVersion, here `1.21.11-fabric`) compiles the raw
  `src/main` sources directly, unprocessed. `stonecutter { files { disable(...) } }` only affects
  generated sources of the other nodes — it does NOT exclude anything from the active node's raw
  compile. Loader isolation therefore needs plain Gradle `sourceSets.main.java.exclude(...)` in
  each per-loader buildscript, in addition to `files.disable` for the generated nodes. Patterns
  must be valid Ant-style file patterns (`java/com/trailersedition/<loader>/**`); a bare trailing
  slash (".../neoforge/") matches nothing.
- Raw sources must be in the vcsVersion's API state (1.21.11): the unselected conditional branch is
  kept inside `/* */` so the raw compile sees valid 1.21.11 code.
- `PoseStack.rotateDegrees(Axis,float)` exists only from 26.3 on (verified by `javap` on the
  NeoForm-recompiled vanilla jars for each version); 26.1/26.2 still use
  `mulPose(Quaternionf)`. Conditional boundary is `>=26.3`, not `>=26.1`.
- 1.21.11 hand renderer is `ItemInHandRenderer` with `renderHandsWithItems(float, PoseStack,
  SubmitNodeCollector, LocalPlayer, int)` — the old `HeldItemRenderer` name does not exist in
  1.21.11 official mappings (mixin renamed accordingly).
- `GameRenderer.getFov(Camera,float,boolean)` is private in both eras; access widener covers it.
  Its FOV override path must go through `Double` (config stores doubles) with `.floatValue()` at
  the callback.
- NeoForge version numbers must be taken from the maven metadata (`maven-metadata.xml`), not
  guessed from the MC version: 21.11.48, 26.1.2.130, 26.2.0.95, 26.3.0.119, 26.4.0.21-beta.

## 7. Preset ↔ STYLE_GUIDE comparison

Preset values were written directly from docs/STYLE_GUIDE.md per-reference mappings. Gaps to
close after runtime testing: true god rays (not feasible yet), DoF strength per preset (not
feasible yet), snow sparkle (snow-biome check not implemented — dustMotes doubles for it), pollen
as distinct from dust (same channel). Everything else in the preset table matches the shipped
values.
