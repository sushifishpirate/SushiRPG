

## Quest 2: Clearing the Threat (Stage 1)
- **Trigger:** Immediately after claiming all 5 Starter Gear items in `SebForgeShopMenu`, the shop auto-closes, Quest 1 (`a_new_beginning_part2`) completes (`QUEST_1_COMPLETED` tag + `QuestManager.clearQuests`), and `OpenAdamQuest2Stage1Payload` opens Adam's Stage 1 dialogue.
- **Dialogue:** `AdamDialogueScreen(true)` plays `dialogue.adam.10`–`dialogue.adam.24` (`adam_dialogue_10.ogg`–`adam_dialogue_24.ogg`).
- **Reward/Next:** On finishing Stage 1, `FinishAdamQuest2Stage1Payload` adds `ADAM_QUEST_2_STAGE1_COMPLETED` and assigns `clearing_the_threat` ("Clearing the Threat") in `QuestRegistry`.

## Monster Camp Chained Paths (2026-12-23)
- Bundled `adam_quest2_looking_at_monster_camp.json` and `adam_quest2_walk_to_monster_camp.json` into `src/main/resources/data/sushirpg/npc_paths/` and added both to `index.json`.
- Added `startChainedPaths(first, firstSpeed, second, secondSpeed)` in `AdamNpcEntity.java` with a per-segment `currentWalkSpeed`.
- In `AdamDialogueNetworking.java` (`FinishAdamQuest2Stage1Payload`), Adam now walks `adam_quest2_walk_to_monster_camp` at **+30% speed** (`0.26 * 1.30 = 0.338`) and then seamlessly transitions into `adam_quest2_looking_at_monster_camp` at normal speed (`0.26`).
- Fixed mismatched `"name"` keys inside `adam_quest2_walk_to_monster_camp.json` and `adam_quest2_looking_at_monster_camp.json` so `NpcPathManager.getSavedPath(...)` resolves both paths correctly (and expanded Adam search radius to `128.0`). Removed the `Follow me!` chat message.

## Monster Camp Cutscene & Encounter (2026-12-24)
- **Trigger:** Right after Adam finishes `adam_quest2_looking_at_monster_camp` (`AdamNpcEntity.setOnPathsFinished(...)`), `MonsterCampCutsceneManager.triggerCamp(...)` runs once per player (`monster_camp_triggered` tag).
- **Spawns:**
  - Goblin Clubber at `(260.5, 100, 76.5)`
  - Goblin Swordsman at `(263.5, 100, 70.5)`
  - Goblin Archer at `(261.5, 100, 64.5)`
  - Goblin Shaman at `(253.5, 100, 67.5)`
  - Undead Goblin at `(252.5, 100, 75.5)`
  - **Goblin King** at `(278.5, 100, 72.5)` (starts `NoAI` static on the ground until all 5 goblins die, then roars and engages).
- **Hide Hand in Cutscenes:** Added `FirstPersonHandsMixin.java` cancelling `FirstPersonHandsAndItemsRenderer.submitHandsWithItems` during `MonsterCampCutsceneClient`, `DungeonCutsceneManager`, and `ShadowburstCutsceneManager`.
- **Cutscene Behavior:**
  - All 5 goblins are frozen during the 6-second (`120` tick) camera pan (`setCutsceneFreezeTicks(120)`) and have `FOLLOW_RANGE = 7.0` so they only aggro within 7 blocks.
  - Client camera (`CameraMixin` + `MonsterCampCutsceneClient`) pans smoothly over the 5 goblins, then glides toward the waiting Goblin King with cinematic black letterbox bars.

## Cutscene & Balance Updates (2026-12-24)
- Added `/sushirpg cutscene monstercamp` to replay the Monster Camp cutscene anytime for tweaks.
- Removed all text from the Monster Camp cutscene (letterbox bars only).
- Extended cutscene to **9 seconds (180 ticks)** with a hard **CUT** between shots:
  - Shot 1 (`0–56%`): smooth pan across the 5 normal goblins.
  - Shot 2 (`56–100%`): hard cut to a low-angle upward pan revealing the Goblin King at `(278.5, 100, 66.5)`.
- Reduced all goblin damage by **25%** (melee stats in `SushirpgEntities.java`, plus Archer arrow, Shaman magic bolt, and King slam in `GoblinMobEntity.java`).

## Cutscene Starter Stick & 8-Block Goblin Hold (2026-12-25)
- **New Item:** `sushirpg:cutscene_starter_stick` (`Cutscene Starter Stick`). Left-click blocks to select them with a lime-green glow (`block_display` + `0x55FF55`).
- **Command:** `/sushirpg cutscenearea create <area> <cutscene>` (tab-completed, e.g. `camp1` / `monstercamp`). Saves to `config/sushirpg_cutscene_areas.json` (and loads bundled `data/sushirpg/cutscene_areas.json`), then resets stick selection to 0 blocks.
- **Removed Auto-Trigger:** Removed `npc.setOnPathsFinished(...)` from `AdamDialogueNetworking.java` so the Camp 1 cutscene only plays when triggered via the Cutscene Starter Stick area (or replay command).
- **8-Block Goblin Hold:** Updated `GoblinMobEntity.tick()` so non-King, non-Treasure goblins stop navigating and stay put until a player is within **8 blocks** (preventing them from wandering away before the player arrives).

## Persistence, Safe Area & Bundled Cutscene Area (2026-12-25)
- **No Despawning:** Added `this.setPersistenceRequired()` and `removeWhenFarAway() -> false` in `GoblinMobEntity.java` so the Goblin King and all other goblins never despawn.
- **Valehart Safe Area:** Removed natural `BiomeModifications.addSpawn(...)` for goblins in `SushirpgEntities.java` so mobs only spawn when triggered by quests, cutscenes, dungeons, or commands.
- **Bundled `camp1` Cutscene Area:** Copied `sushirpg_cutscene_areas.json` (`camp1` → `monstercamp`) into `src/main/resources/data/sushirpg/cutscene_areas.json`.
