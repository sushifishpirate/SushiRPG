# Quests, Quest Log GUI & Waypoint Tracker

## Quest System (`QuestRegistry.java`, `QuestManager.java`)
- **Starter Quest Auto-Accept Disabled**: `checkStarterVillageQuest` no longer auto-assigns `"Sanctuary Ahead"` (`reach_village`) on first join.
- **Active Story Quest (`"A New Beginning"`)**:
  - **Part 1** (`a_new_beginning`): Assigned after Adam's dialogue — *"Follow Adam to Sebastian"*.
  - **Part 2** (`a_new_beginning_part2`): Assigned after Sebastian's Quest 1 dialogue — *"Claim Starter Gear from Sebastian"*, and automatically opens **Seb's Forge Shop** (`SebForgeShopMenu.java`).
- **Intro Disabled on Join**: `IntroServerManager.startIntro`, `IntroNetworking.sendStart`, `IntroManager.start`, and `IntroManager.startImmediate` are disabled so the intro does not play on world join/creation or after class selection, while **Class Selection** remains active.
- **Testing Commands** (`SushirpgCommands.java`):
  - `/quest reset <chapter-1|quest-1>` — Clears active quests and resets Chapter 1 / Quest 1 tags.
  - `/npc dialouge reset <adam|sebastian> <dialouge-1>` — Resets the specified NPC's dialogue state.
- **Seb's Forge Shop** (`SebForgeShopMenu.java`, `RpgTooltipEnhancer.java`):
  - 3-row Chest GUI (`§6§lSeb's Forge Shop`) with 1x **Rusted Knife**, **Rogue Helmet**, **Rogue Chestplate**, **Rogue Leggings**, **Rogue Boots** (0 Gold, 1 stock each).
  - Instant in-place slot refresh on purchase without closing the GUI (`§a{amount} remaining` → `§c0 remaining`), with Cost/Stock/Click lines rendered cleanly above the bottom `COMMON` / `ARMOR` / `WEAPON` badges.
  - Cannot be closed until all free starter items are claimed (re-opens immediately; sends Sebastian's warning once on close #1, then #5, #10, #15..., and blocks `E`/`Esc` key presses in `SushirpgClient.java`).
- **Player Progression Tags**:
  - `ADAM_QUEST_1_COMPLETED` — Earned after finishing Adam's dialogue; unlocks Sebastian interaction.
  - `SEBASTIAN_QUEST_1_COMPLETED` — Earned after finishing Sebastian's Quest 1 dialogue.
  - `A_NEW_BEGINNING_COMPLETED` — Marks Chapter 1 Quest 1 as `COMPLETED` in the Quest Log.

## Story Quest Log GUI (`QuestLogMenu.java`)
- **Keybind**: Configurable **`O`** (`key.sushirpg.quest_log` — *"Open Quest Log"* in Minecraft Keybinds).
- **Layout**: 3-row Chest GUI (`GENERIC_9x3`) with `GRAY_STAINED_GLASS_PANE` filler.
  - **Main Page**:
    - Slot 13 (index 12): **Chapter 1: The Awakening** (`WRITABLE_BOOK`, enchanted glint when completed).
    - Slot 15 (index 14): **Chapter 2: Coming Soon** (`WRITABLE_BOOK`, unlocked when Chapter 1 is completed).
  - **Chapter 1 Page**:
    - Quest 1: **A New Beginning** (`LIME_DYE` = `§a§lCOMPLETED`, `GRAY_DYE` = `§e§lPENDING`).
    - Quest 2: **Coming Soon** (`RED_DYE` = `§c§lLOCKED`).
  - **Lore Format**: `{QuestLoreLine1..N}` + `{QuestStatus}` (`§a§lCOMPLETED`, `§c§lLOCKED`, `§e§lPENDING`).

## Quest Tracker HUD & Waypoint Tracker
- **Quest Tracker** (`QuestHudElement.java`):
  - Positioned on the **middle-right** of the screen.
  - SushiRPG dark obsidian + gold corner-stud panel showing bold gold quest title and concise `◆` objectives with automatic multi-line word wrapping.
- **Waypoint Tracker** (`WaypointArrowHudElement.java`):
  - Registered as `WAYPOINT_TRACKER` (`sushirpg:waypoint_tracker`) for reusable distance/direction tracking across quests.
