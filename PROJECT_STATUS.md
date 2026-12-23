# Project status

**Current stage:** 2 of N - Reincarnation Introduction & Custom Leveling/XP System.

## Done
- Fabric entry points, metadata (`sushirpg`, "Sushi RPG"), sounds.json
- Server-authoritative once-per-player-per-world flag (persistent Fabric data attachment, copied on death)
- Intro sequence data + client cutscene screen + queued narration playback (skips missing files)
- Networking: `StartIntroPayload` (S2C), `IntroFinishedPayload` (C2S, validated by elapsed time)
- Server-side restrictions for players in the intro only
- All 11 intro narration sound files generated with natural neural voice (`en-US-AvaNeural`, 44.1 kHz mono OGG)
- Custom mob visual overhaul: all 11 entity textures (goblin, rat, snake, 3 slimes, wolf, bandit, zombie, skeleton, spider) rebuilt with the UV-aware `build_epic_textures.py` painter — layered material ramps, per-face lighting, grime/fur/scale/cloth/metal/bone detail, custom decals, and opaque padding bleed. Model UVs were remapped/relocated to eliminate island collisions while keeping all 3D detail geometry.
- Custom Leveling System (completely separate from vanilla Minecraft XP):
  - Progression curve: Base XP 26, multiplier 1.5x per level (`LevelCurve`)
  - Configurable max level cap (currently set to 1)
  - Persistent player data attachment (`copyOnDeath()`) preserving Level and XP across death/respawn
  - Mob kill listener (`ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY`) awarding custom XP
  - Mob XP config (`config/sushirpg/mob_xp.json`) populated with all 90 Minecraft mobs through 26.3, defaulted to 1 XP
  - Level-up announcements: cinematic title/subtitle banner (`Leveled up`), level-up audio, chat feedback
  - Admin/testing commands: `/sushirpg xp <add|set>`, `/sushirpg level set`, `/sushirpg reload`
- Client HUD:
  - Top-left golden hexagon Level badge + connected capsule XP progress bar
  - Smooth glide interpolation for XP bar fill
  - Pulse and glow animations on level up
  - Displays Level number and "current / required XP" (or "MAX LEVEL" when capped)


## Next actions
1. Playtest: first join, skip button / keys, narration audio synchronization, die + respawn, rejoin.
2. Tune timings in `IntroSequence` if needed to match custom voice pacing.

## Rules for future sessions
- Do NOT start RPG systems (levels, weapons, armor, mobs, quests, HUD) until the user asks.
- Keep client-only code in `src/client`; `src/main` must stay dedicated-server safe.
- Update README.md and this file when architecture changes.
