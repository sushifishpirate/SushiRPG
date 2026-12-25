# Void World & Valehart Kingdom Blueprint

- **Void Overworld:** `src/main/resources/data/minecraft/dimension/overworld.json` overrides `minecraft:overworld` with a `minecraft:flat` generator using `minecraft:the_void` biome and empty `layers`, removing all normal Minecraft terrain generation.
- **Blueprint Pasting:** `Valehart_Kingdom.bp` is bundled at `src/main/resources/data/sushirpg/structures/valehart_kingdom.bp`.
- **`AxiomBlueprintPaster.java`:** On `ServerLifecycleEvents.SERVER_STARTED`, parses the Axiom `.bp` binary/GZip NBT `BlockRegion` sections and pastes them into the Overworld at `(0, 64, 0)` (once per world, tracked by `sushirpg_blueprint_pasted` in the world folder), then sets the Overworld spawn to `(0, 66, 0)`.

## Relighting Fix (2026-12-19)
- After writing schematic blocks directly into `LevelChunkSection`s in `AxiomBlueprintPaster.java`, chunks now call `Heightmap.primeHeightmaps(...)`, `chunk.initializeLightSources()`, `chunk.setLightCorrect(false)`, and `lightEngine.lightChunk(chunk, false)` so sky light and all light blocks compute properly (fixing dark/pitch-black entities and grass with shaders).

## Gradual In-World Relighting (2026-12-19)
- Removed `lightEngine.lightChunk` inside `SERVER_STARTED` (which caused `LayerLightSectionStorage` NPEs and hangs on full pasted chunks).
- Instead, `AxiomBlueprintPaster` collects light-emitting blocks (`state.getLightEmission() > 0`) within 160 blocks of `(0, 64, 0)` and queues sky-light grid checks around spawn `(0, 65, 0)`, Adam `(9, 65, 22)`, and Sebastian `(-12, 65, 72)`.
- `AxiomBlueprintPaster.registerTick()` drains those queues via `lightEngine.checkBlock(pos)` on `ServerTickEvents.END_SERVER_TICK` (200 sky checks + 400 block-light checks per tick) with zero hang.

## Section Block Counts & Light DataLayer Fix (2026-12-19)
- Root cause of black grass/vines/Adam under shaders: `LevelChunkSection.setBlockState(..., false)` skipped `recalcBlockCounts()` and `lightEngine.updateSectionStatus(SectionPos, false)`, so sections stayed marked empty with no allocated light `DataLayer`s.
- Fixed in `AxiomBlueprintPaster.java` by calling `sections[s].recalcBlockCounts()` and `lightEngine.updateSectionStatus(SectionPos.of(cpos, chunk.getSectionYFromSectionIndex(s)), false)` for every non-empty pasted section before priming heightmaps and draining `checkBlock`.

## Updated World Schematic & Fast Paste (2026-12-22)
- Replaced bundled schematic with `f:\Downloads\Valehart1.schem` (`valehart_kingdom.schem`, 4.28 MB).
- Optimized `AxiomBlueprintPaster.java` for faster, smoother world generation:
  - Uses direct `BlockState[]` and `boolean[] isEmissive` arrays instead of `HashMap<Integer, BlockState>` lookups per block.
  - Caches the last `LevelChunk` and `LevelChunkSection` so consecutive blocks in the same section skip map lookups.
  - Replaced per-block division/modulo index math with nested `(y, z, x)` loops.

## Pale Garden Biome (2026-12-22)
- Changed `src/main/resources/data/minecraft/dimension/overworld.json` biome from `minecraft:the_void` to `minecraft:pale_garden` so the void world (including the entire 1000×1000 area around `0, 0`) uses Pale Garden grass/foliage colors without touching the pasted build.
- **Updated (1000×1000 Only):** Reverted `overworld.json` to `"biome": "minecraft:plains"`. In `AxiomBlueprintPaster.java`, only biome cells within `x ∈ [-500, 499]` and `z ∈ [-500, 499]` around `(0, 0)` are set to `Biomes.PALE_GARDEN` via `LevelChunkSection.fillBiomesFromNoise`. Everything outside stays `minecraft:plains`.

## Raised Paste Height to Y = 100 (2026-12-23)
- Updated `AxiomBlueprintPaster.java` (`src/main/java/com/sushifishpirate/sushirpg/world/AxiomBlueprintPaster.java`):
  - `ORIGIN`: `(0, 64, 0)` → `(0, 100, 0)`
  - Sky/block relight `spawnArea`: `Y = 65` → `Y = 101`
  - Adam NPC spawn: `(9.5, 64.0, 22.5)` → `(9.5, 100.0, 22.5)`
  - Sebastian NPC spawn: `(-12.324, 64.0, 72.501)` → `(-12.324, 100.0, 72.501)`

## Map Update: Valehart_V1.schem (2026-12-25)
- Replaced `src/main/resources/data/sushirpg/structures/valehart_kingdom.schem` with `f:\Downloads\Valehart_V1.schem` (`4,257,782` bytes).
- Kept all coordinates unchanged (`ORIGIN = (0, 100, 0)`, NPC spawns unchanged).
