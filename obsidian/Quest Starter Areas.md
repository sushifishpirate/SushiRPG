# Quest Starter Areas & Shop Delay

## 1. Forge Shop → Adam Quest 2 Stage 1 Delay
- In `SebForgeShopMenu.java`, after all Starter Gear is claimed and the shop closes, `OpenAdamQuest2Stage1Payload` is scheduled **70 ticks (3.5 seconds)** later via `ServerTickEvents.END_SERVER_TICK` instead of opening immediately.

## 2. NPC Walking Path Quest Starting Stick (`npc_walking_path_quest_starting_stick`)
- **Item:** Registered in `SushirpgItems.NPC_WALKING_PATH_QUEST_STARTING_STICK` (`en_us.json`: `"NPC WALKING PATH QUEST STARTING STICK"`).
- **Selection:** Left-clicking blocks with the stick selects them in `QuestStarterAreaManager` and renders a lime-green glow (`0x55FF55` `DustParticleOptions`).
- **Command:** `/npc queststarterarea create <area> <quest> <stage>` saves the selected blocks to `config/sushirpg_quest_starter_areas.json` and resets the stick's selection to 0 blocks.
- **Trigger:** When a player steps on any block in a saved area, the blocks unglow, the player is tagged (`qsa_<area>` and `<quest>_<stage>`), and `QuestManager.assignQuest(player, quest)` is called.

## Quest 1 Unification & Dialogue-First Triggers
- Removed `a_new_beginning_part2` from `QuestRegistry` and `AdamDialogueNetworking`; Quest 1 is now a single quest (`a_new_beginning`) with stages (Stage 1: Adam's dialogue, Stage 2: Walk to Sebastian, Stage 3: Sebastian's dialogue, Stage 4: Starter Gear).
- Stepping on a Quest Starter Area block for `a_new_beginning` + `Stage_3` triggers `OpenSebastianDialoguePayload` (Sebastian's newcomer dialogue) first; `clearing_the_threat` + `Stage_1` triggers `OpenAdamQuest2Stage1Payload`.

## Prerequisite Checks (2026-12-23)
- Added `STAGE_PREREQUISITES` map in `QuestStarterAreaManager.java` so stepping on a Quest Starter Area block will **not** activate, consume (`qsa_<area>`), or unglow the area until the player has completed its prerequisite quest/stage:
  - `a_new_beginning:stage_2` / `stage_3` → requires `ADAM_QUEST_1_COMPLETED`
  - `a_new_beginning:stage_4` → requires `SEBASTIAN_QUEST_1_COMPLETED`
  - `clearing_the_threat:stage_1` → requires `QUEST_1_COMPLETED`
  - `clearing_the_threat:stage_2` → requires `ADAM_QUEST_2_STAGE1_COMPLETED`
  - `clearing_the_threat:stage_3` → requires `clearing_the_threat_stage_2`

## Y = 100 Coordinate Update (2026-12-23)
- Shifted all Y coordinates by `+36` (`63 → 99`, standing height `Y = 100`) in:
  - `src/main/resources/data/sushirpg/npc_paths/adam_quest1_walk_to_seb_first_time.json` (64 points) and `Sushi Test/config/sushirpg/npc_paths/`
  - `src/main/resources/data/sushirpg/quest_starter_areas.json` (67 blocks) and `Sushi Test/config/sushirpg_quest_starter_areas.json`
