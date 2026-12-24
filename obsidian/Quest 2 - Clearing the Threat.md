

## Quest 2: Clearing the Threat (Stage 1)
- **Trigger:** Immediately after claiming all 5 Starter Gear items in `SebForgeShopMenu`, the shop auto-closes, Quest 1 (`a_new_beginning_part2`) completes (`QUEST_1_COMPLETED` tag + `QuestManager.clearQuests`), and `OpenAdamQuest2Stage1Payload` opens Adam's Stage 1 dialogue.
- **Dialogue:** `AdamDialogueScreen(true)` plays `dialogue.adam.10`–`dialogue.adam.24` (`adam_dialogue_10.ogg`–`adam_dialogue_24.ogg`).
- **Reward/Next:** On finishing Stage 1, `FinishAdamQuest2Stage1Payload` adds `ADAM_QUEST_2_STAGE1_COMPLETED` and assigns `clearing_the_threat` ("Clearing the Threat") in `QuestRegistry`.

## Monster Camp Chained Paths (2026-12-23)
- Bundled `adam_quest2_looking_at_monster_camp.json` and `adam_quest2_walk_to_monster_camp.json` into `src/main/resources/data/sushirpg/npc_paths/` and added both to `index.json`.
- Added `startChainedPaths(first, firstSpeed, second, secondSpeed)` in `AdamNpcEntity.java` with a per-segment `currentWalkSpeed`.
- In `AdamDialogueNetworking.java` (`FinishAdamQuest2Stage1Payload`), Adam now walks `adam_quest2_walk_to_monster_camp` at **+30% speed** (`0.26 * 1.30 = 0.338`) and then seamlessly transitions into `adam_quest2_looking_at_monster_camp` at normal speed (`0.26`).
- Fixed mismatched `"name"` keys inside `adam_quest2_walk_to_monster_camp.json` and `adam_quest2_looking_at_monster_camp.json` so `NpcPathManager.getSavedPath(...)` resolves both paths correctly (and expanded Adam search radius to `128.0`). Removed the `Follow me!` chat message.
