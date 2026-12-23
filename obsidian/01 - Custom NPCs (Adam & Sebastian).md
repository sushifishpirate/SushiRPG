# Custom NPCs (Adam & Sebastian)

## Direct `.bbmodel` Rendering Engine
- **`BbModel.java`** (`src/client/java/com/sushifishpirate/sushirpg/client/entity/BbModel.java`): Loads Blockbench `.bbmodel` files directly with per-face UVs, bone hierarchy, and keyframe animations (`idle`, `walking`, etc.), skipping `visibility: false` and `hitbox`/`bounding` cubes.
- **`SebastianBbModel.java`** (`src/client/java/com/sushifishpirate/sushirpg/client/entity/sebastian/SebastianBbModel.java`): Isolated `.bbmodel` loader for Sebastian, reading `groups[]` pivot origins/rotations (Blockbench 5.0+ format) and mapping his `64×128` texture (`sebastian.png`).

## Adam (`sushirpg:adam_npc`)
- **Entity**: `AdamNpcEntity.java` — Static, unpushable, invulnerable NPC.
- **Model & Texture**: `assets/sushirpg/models/entity/adam.bbmodel` & `assets/sushifishpirate/textures/entity/adam.png` (`64×64`).
- **Glow**: Cyan/Aqua (`TeamColor.AQUA` / `0xFF55FFFF` outline).
- **Nameplate** (`AdamRenderer.java`):
  - `§b§lAdam`
  - `§e§l⚑ The Guide`
  - `§a§lCLICK TO START QUEST` (hidden after dialogue completes, with no vertical gap).
- **Animations**: Plays `idle` when standing still, `walking` when following a path.

## Sebastian (`sushirpg:sebastian_npc`)
- **Entity**: `SebastianNpcEntity.java` — Static, unpushable, invulnerable NPC.
- **Model & Texture**: `assets/sushirpg/models/entity/sebastian.bbmodel` & `assets/sushirpg/textures/entity/sebastian.png` (`64×128`).
- **Glow**: Light Green (`TeamColor.GREEN` / `0xFF55FF55` outline).
- **Nameplate** (`SebastianRenderer.java`):
  - `§a§lSebastian`
  - `§e§l⚒ The Master Smith`
- **Animations**: Loops `alone` (80%) / `fidget` (20%) until right-clicked; on interaction plays `greet` once then loops `idle`.
- **Gate & Cooldown**:
  - Requires `ADAM_QUEST_1_COMPLETED` player tag; otherwise does nothing and sends `§e[NPC] §a§lSebastian §7> §fPlease speak with §bAdam §fbefore §6Interacting §fwith me.` every 10th click.
  - Silent 6-second (`120`-tick) cooldown prevents spamming `greet`.

## NPC Path Maker & Commands
- **Item**: `NPC WALKING PATH MAKER STICK` (`sushirpg:npc_walking_path_maker_stick`).
  - **Left-click** blocks 1-by-1 to record a path (`NpcPathManager.java`).
  - **Sneak + Right-click** to clear the current recording.
- **Commands** (`SushirpgCommands.java`):
  - `/sushirpg npcspawn <adam|sebastian>` (with tab completion)
  - `/npc create <path_name>` — Saves path to `config/sushirpg/npc_paths/` and `src/main/resources/data/sushirpg/npc_paths/`, then resets the stick to 0 blocks.
  - `/npc testwalk <npc> <walking_path>` — Walks nearest NPC along saved path.
  - `/npc walk <path_name> <npc_name>` — Teleports NPC to block #1 and walks the path.
