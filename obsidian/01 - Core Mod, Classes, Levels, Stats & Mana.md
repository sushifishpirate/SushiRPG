# Core Mod, Classes, Levels, Stats & Mana

## 1. Entry Points
- **`Sushirpg.java`** (`src/main/java/com/sushifishpirate/sushirpg/Sushirpg.java`): Common initializer (`ModInitializer`) registering sounds, entities, classes, networking, intro, leveling, mana, stats, abilities, loot, dungeons, quests, NPCs, and commands.
- **`SushirpgClient.java`** (`src/client/java/com/sushifishpirate/sushirpg/client/SushirpgClient.java`): Client initializer (`ClientModInitializer`) registering HUD elements, entity renderers, model layers, tooltips, keybindings (`L` for Stats, `O` for Quest Log), and client networking.

## 2. RPG Classes (`rpgclass` & `client/rpgclass`)
- **Classes** (`RpgClass.java`, `RpgClassDef.java`, `RpgClassRegistry.java`):
  - **Assassin**, **Warrior**, **Tank**, **Ranger**, **Mage** — each with distinct base stats, weapon/armor restrictions (`ClassEquipmentRestriction.java`), and class-specific abilities.
- **Persistence & Sync**: `PlayerClassData.java`, `ClassManager.java`, `ClassNetworking.java`, `SyncClassPayload.java`, `ChooseClassPayload.java`, `StartClassSelectionPayload.java`.
- **Client UI**: `ClassSelectionScreen.java` lets new players pick their RPG class.

## 3. Custom Leveling & XP System (`level` & `client/level`)
- **Progression Curve** (`LevelCurve.java`): Base XP `26`, `1.5x` multiplier per level, configurable max level cap (`LevelConfig.java`).
- **Persistence** (`PlayerLevelData.java`): Server-authoritative Fabric data attachment with `copyOnDeath()` so Level and XP persist across death/respawn.
- **Mob XP** (`MobXpConfig.java`, `MobKillXpListener.java`): `config/sushirpg/mob_xp.json` populated with Minecraft mobs; awards custom XP on `ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY`.
- **HUD** (`LevelHudElement.java`): Top-left golden hexagon Level badge + connected capsule XP bar with smooth glide interpolation and level-up pulse/glow.
- **Admin Commands** (`SushirpgCommands.java`): `/sushirpg xp <add|set>`, `/sushirpg level set`, `/sushirpg reload`.

## 4. Stats System (`stats` & `client/stats`)
- **Attributes** (`PlayerStatsData.java`, `PlayerStatsManager.java`, `StatsNetworking.java`, `SyncStatsPayload.java`, `UpgradeStatPayload.java`).
- **Client Menu**: `StatsScreen.java` & `ClientStatsInput.java` — opened with **`L`** (`key.sushirpg.open_stats_menu`).

## 5. Mana & Abilities (`mana`, `ability`, `client/mana`, `client/ability`)
- **Mana**: `PlayerManaData.java`, `ManaManager.java`, `ManaNetworking.java`, `SyncManaPayload.java`, `ManaHudElement.java`.
- **Abilities**: `Ability.java`, `AbilityRegistry.java`, `AbilityManager.java`, `AbilityNetworking.java`, `CastAbilityPayload.java`, `SyncCooldownPayload.java`, `AbilityHudElement.java`, `ClientAbilityInput.java`.
- **Assassin Abilities**: `ShadowStepAbility.java`, `ShadowburstAbility.java`, `ShadowburstCutsceneManager.java`, `StartShadowburstCutscenePayload.java`, `ShadowburstEffectEntity.java`.
