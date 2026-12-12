# Trailers Edition — Cinematic Style Guide

This guide translates the *look* of official Minecraft game-drop trailers into mod configuration
values. It is **style only**: no footage, frames, music, textures, logos or other assets from any
official video are copied, traced, bundled or redistributed here. All referenced works remain the
property of Mojang Studios / Microsoft and their production studios (Brikk Animation, Filmic Art,
Svep Studios, Element Animation and others).

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.

## How to read this guide

Each reference entry lists: shot types used, apparent lens/FOV character, depth of field, time of
day, palette and grading, fog/haze, bloom and god rays, particles, and animation timing — followed
by the concrete config values this mod derives from it. Descriptions are compiled from official
video titles, chapter/transcript summaries, the Minecraft Wiki cinematic pages, and key art; the
author cannot watch video, so every entry is graded **verified** (title/date/source confirmed) or
**unverified** (inferred from secondary descriptions). See docs/REFERENCE_MAP.md for the source
URL of each entry.

## Global trailer language

Across Update Aquatic (2018) through Deep Freeze (2026), the modern drop trailers (produced
predominantly by Brikk Animation and Filmic Art) share a recognizable cinematic grammar:

- **Camera**: long, unhurried dolly and crane moves; orbits at landmark reveals; slow push-ins on
  character faces for beats; handheld micro-shake only during action beats.
- **Lens/FOV**: slightly narrow FOV (roughly equivalent to in-game FOV 60–75) with mild
  perspective compression on landscape reveals; wider only in fast fly-throughs (Nether-style).
- **Depth of field**: pronounced foreground/background separation in character close-ups.
- **Time of day**: heavy use of golden hour (sunrise reveals, campfire scenes) and blue hour
  (pale garden, ancient city scenes); harsh noon is rare and used for comedy beats.
- **Palette/grading**: warm amber highlights + teal-blue shadows in overworld scenes; deep reds
  and ember orange in Nether scenes; desaturated cyan-grey for deep dark / pale garden scenes.
- **Fog/haze**: strong aerial haze on wide landscape reveals; mist hugging ground in swamp/forest.
- **Bloom/god rays**: moderate bloom on emissives (lava, lanterns, glow berries); god rays through
  canopy and cave mouths; strongest in The Wild Update and Trails & Tales-era looks.
- **Particles**: drifting dust motes in light shafts, fireflies at dusk, pollen in meadows, snow
  sparkle, ember rise near lava, soft rain with mist.
- **Timing**: establishing shot 6–10 s, move-on-settle pattern (ease-out), action cuts 1–2 s,
  title beat lands on a slow push-in.

## Per-reference breakdowns

Dates and titles below are verified against the Minecraft Wiki "Mojang cinematics" page and the
linked official sources unless marked otherwise.

### Update Aquatic (2018) — *unverified details, verified era*
- **Look**: underwater drift shots, strong blue grading, god rays through the surface, bubbles.
- **Config mapping**: `ocean_calm` preset (letterbox 2.39, fog 0.45, blueHour on, underwaterBob
  0.8, slow damping 0.9); underwater_drift shot template.

### Village & Pillage: Official Trailer — Svep Studios, April 23, 2019 — *verified*
- **Look**: warm village pull-backs, morning light, gentle crane rise over rooftops, soft fog in
  valleys; comedic timing with quick push-ins on villagers.
- **Config mapping**: `cozy_dawn` preset (letterbox 2.0, damping 0.85, goldenHour on, sunGlow
  0.9); `village_pull_back` and `push_in` shot templates.

### Buzzy Bees: Official Trailer — Svep Studios, December 11, 2019 — *verified*
- **Look**: macro-ish close framing, pollen particles, pastel grading.
- **Config mapping**: dust motes maxed (1.0), pollen ≈ dustMotes 1.0, soft bloom (0.3), warm grade
  mild (0.3).

### Nether Update: Official Trailer — Svep Studios, June 24, 2020 — *verified*
- **Look**: fly-through at speed, ember particles, intense orange/red grade, heavy bloom on lava,
  handheld shake during danger beats.
- **Config mapping**: `nether_fury` preset (shake 0.45, glowBoost 1.0, fog 0.7, sprintFovEase
  1.0); `nether_fly_through` shot template.

### Caves & Cliffs Part I / Part II trailers — Svep Studios, June 8 / November 30, 2021 — *verified*
- **Look**: Part I vignette-style feature beats; Part II cave descent with single lantern, deep
  shadows, cold blue grade, dust in light shafts; summit crane reveal at dawn.
- **Config mapping**: `deep_dark` preset (fog 0.8, sunGlow 0.1, blueHour, shake 0.2);
  `cave_descent` and `cliff_edge_reveal` shot templates.

### The Wild Update: What Will You Uncover? / Where Will You Wander? / Craft Your Path — Brikk
Animation, June 5–7, 2022 — *verified*
- **Look**: ancient city suspense (slow dolly, near-black shadows, cyan sculk accents); lush cave
  warmth with god rays and spore blossoms; campfire golden-hour framing.
- **Config mapping**: deep_dark for ancient city; cozy_dawn for campfire; god-ray-heavy scenes →
  High/Cinematic tier with bloom ≥ 0.5.

### Trails & Tales Update: Official Launch Trailer — Brikk Animation, June 7, 2023 — *verified*
- **Look**: four-color journey vignettes, cherry grove pastels, pollen drift, orbit around camel
  caravan, crane-up on trail reveal.
- **Config mapping**: `epic_adventure` preset; `orbit` and `crane` templates; dustMotes 0.8,
  bloom 0.5, warm grade 0.45.

### Armored Paws drop — Official Trailer — Filmic Art, April 23, 2024 — *verified*
- **Look**: badlands dust haze, low-angle wolf pack tracking dolly, late-afternoon amber.
- **Config mapping**: dustMotes 0.8, fog 0.5 (dust haze), GradeWarm 0.55, `dolly` template.

### Tricky Trials Update Official Trailer — Brikk Animation, June 13, 2024 — *verified*
- **Look**: trial chamber symmetry, hard top light, quick orbit reveals, impact sparks.
- **Config mapping**: `orbit` template, impactParticles 0.9, blueHour grade in chamber scenes.

### Bundles of Bravery — Official Trailer — Brikk Animation, October 22, 2024 — *verified*
- **Look**: bright day lighting, snap-zoom push-ins on bundle open, light handheld bounce.
- **Config mapping**: shake 0.15, push_in template at higher speed (2x), bloom 0.35.

### The Garden Awakens — Official Trailer — Filmic Art, December 3, 2024 — *verified*
- **Look**: pale garden desaturation, blue-grey grade, thick ground mist, slow creep-in dolly,
  creaking reveal with near-silhouette backlight.
- **Config mapping**: `deep_dark` variant with fog 0.9, GradeCool 0.7 (blue hour chain), slow
  damping 0.9; grain 0.35 for filmic texture.

### Spring to Life — Official Minecraft Trailer — Brikk Animation, March 25, 2025 — *verified*
- **Look**: meadow pollen, warm dawn gradient sky, soft everything; fireflies at dusk beat.
- **Config mapping**: `cozy_dawn`; fireflies 0.6, skyGradient 0.8, goldenHour on.

### CHASE THE SKIES WITH VIBRANT VISUALS — Official Minecraft Trailer — Brikk Animation, June 17,
2025 — *verified*
- **Look**: aerial follows above the clouds, wide panorama pulls, strong sun glow, cloud-volume
  feel, happy ghast drift.
- **Config mapping**: `cliff_edge_reveal` and `crane` templates raised; sunGlow 1.0, fog 0.4,
  letterbox 2.39, FOV multiplier 0.9 (compressed perspective).

### The Copper Age — Official Minecraft Trailer — Filmic Art, October 1, 2025 — *verified*
- **Look**: workshop interior warm practicals (lanterns, copper glow), macro detail shots, bloom
  on metal highlights, gentle orbital moves around the copper golem.
- **Config mapping**: `orbit` template, bloom 0.7, glowBoost 0.7, warm grade 0.5.

### Mounts of Mayhem — Official Minecraft Trailer — Brikk Animation, December 9, 2025 — *verified*
- **Look**: badlands chase, low tracking shots, spear impacts with quick shake, dust walls, dusk
  horizon chase finale.
- **Config mapping**: `nether_fury`-style shake (0.4) but overworld palette: GradeWarm 0.55,
  impactParticles 1.0, `dolly` at 2x speed.

### Tiny Takeover — Official Minecraft Trailer — Brikk Animation, March 24, 2026 — *verified*
- **Look**: ground-level micro-camera for baby mobs, shallow focus feel, bright soft daylight,
  comedic snap push-ins.
- **Config mapping**: FOV 1.1 (wider for closeness), shake 0.1, bloom 0.35, letterbox 2.0.

### Chaos Cubed — Official Minecraft Trailer — Brikk Animation, June 16, 2026 — *verified*
- **Look**: sulfur cave palette (sulfur yellow, cinnabar red accents), bouncy physical comedy,
  medium shots, cave haze.
- **Config mapping**: fog 0.6, GradeWarm 0.45, cave dust 0.6, `push_in`.

### Wilderness Bound — Official Minecraft Trailer — Filmic Art, September 15, 2026 — *verified*
- **Look**: dappled forest light shafts, camp scenes at golden hour, creeper beat with fast
  pull-back and whip-pan energy.
- **Config mapping**: `village_pull_back` at 1.5x, god-ray-heavy bloom 0.6, goldenHour on,
  dustMotes 1.0.

### Deep Freeze — Official Minecraft Trailer — December 8, 2026 — *verified (title/date);
production studio per wiki marked [verify]*
- **Look**: ice cave blues, breath vapor, cold desaturated grade, race sequence with fast dolly,
  frostbite reveal in deep shadow.
- **Config mapping**: `deep_dark` + GradeCool 0.75 (blue chain), fog 0.8, shake 0.3, snow sparkle
  → dustMotes 0.5.

### Minecraft Live reels and launcher/Java promo cinematics — 2019–2026 — *unverified details*
- Recurring elements: logo beat on slow push-in, title card over wide landscape at golden hour,
  montage pacing of 1–2 s cuts. Treated in this mod as the global timing defaults above.
- Not mapped to a dedicated preset; the global defaults and `epic_adventure` reflect them.

## Preset ↔ reference traceability

| Preset | Primary references (2–3 each) |
|---|---|
| `epic_adventure` | Trails & Tales launch trailer; Chase the Skies trailer; Armored Paws trailer |
| `cozy_dawn` | Village & Pillage trailer; Spring to Life trailer; Buzzy Bees trailer |
| `deep_dark` | Caves & Cliffs Part II trailer; The Wild Update "What Will You Uncover?"; The Garden Awakens trailer |
| `nether_fury` | Nether Update trailer; Mounts of Mayhem trailer; Tricky Trials trailer |
| `ocean_calm` | Update Aquatic era; Ocean-related Minecraft Live reels (unverified details) |
| `vanilla_plus` | Neutral baseline across Bundles of Bravery / Tiny Takeover daylight looks |

## Rules observed by this project

1. Style only: no footage, frames, audio, textures, logos or key art are copied or bundled.
2. No hotlinking: docs cite source pages, never embed remote media.
3. Unverified items are labeled; never invented titles, URLs or dates.
4. All particle/textures in the mod are vanilla Minecraft particles or original/CC0 assets.
