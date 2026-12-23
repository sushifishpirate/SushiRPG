

## Quest 2: Clearing the Threat (Stage 1)
- **Trigger:** Immediately after claiming all 5 Starter Gear items in `SebForgeShopMenu`, the shop auto-closes, Quest 1 (`a_new_beginning_part2`) completes (`QUEST_1_COMPLETED` tag + `QuestManager.clearQuests`), and `OpenAdamQuest2Stage1Payload` opens Adam's Stage 1 dialogue.
- **Dialogue:** `AdamDialogueScreen(true)` plays `dialogue.adam.10`–`dialogue.adam.24` (`adam_dialogue_10.ogg`–`adam_dialogue_24.ogg`).
- **Reward/Next:** On finishing Stage 1, `FinishAdamQuest2Stage1Payload` adds `ADAM_QUEST_2_STAGE1_COMPLETED` and assigns `clearing_the_threat` ("Clearing the Threat") in `QuestRegistry`.
