# Goblin Pack 3D Mobs (Replacing Old Mobs)

- **Removed Old Mobs:** Deleted `GoblinEntity`, `RatEntity`, `SnakeEntity`, `WildWolfEntity`, `BanditEntity`, `RpgZombieEntity`, `RpgSkeletonEntity`, `RpgSpiderEntity`, `RpgSlimeEntity`, `TestMobEntity`, and all of their corresponding `*Model.java` and `*Renderer.java` classes.
- **Added 3D `.bbmodel` Assets:** Copied `goblin_*.bbmodel` and `goblin*.png` from `GoblinPack-3.2` into:
  - `src/main/resources/assets/sushirpg/models/entity/goblins/`
  - `src/main/resources/assets/sushirpg/textures/entity/goblins/`
- **Entities & Renderer:**
  - `GoblinMobEntity.java` — reusable Monster base with synched action animations (`attack`/`shoot`/`cast`/`melee`, `hurt`), passive loot panic mode for `goblin_treasure`, and configurable stats.
  - `GoblinBbRenderer.java` — reusable direct `.bbmodel` renderer with `idle`, `walk`, `death`, and action animation playback, plus a minimum ambient light floor (`8`) for shader compatibility.
- **Registered Goblin Types (`SushirpgEntities.java`):**
  - `sushirpg:goblin_archer` (Goblin Archer, `shoot`)
  - `sushirpg:goblin_club` (Goblin Clubber, `melee`)
  - `sushirpg:goblin_sword` (Goblin Swordsman, `melee`)
  - `sushirpg:goblin_shaman` (Goblin Shaman, `cast`)
  - `sushirpg:goblin_king` (Goblin King, `attack`)
  - `sushirpg:goblin_treasure` (Treasure Goblin, passive panic)
  - `sushirpg:goblin_undead` (Undead Goblin, `melee`)
- **Spawns & Integrations:**
  - Overworld spawns updated to Goblin Clubber, Swordsman, Archer, Undead, and Shaman.
  - `DungeonManager.java` now spawns `GOBLIN_CLUB`, `GOBLIN_SWORD`, `GOBLIN_ARCHER`, and `GOBLIN_UNDEAD`.
  - `/sushirpg spawntestmob <common|rare|epic|legendary>` now spawns `GOBLIN_CLUB`, `GOBLIN_SWORD`, `GOBLIN_SHAMAN`, and `GOBLIN_KING`.

## Model & Ability Fixes (2026-12-19)
- **UV Rotation Support (`BbModel.java`):** Added per-face Blockbench UV rotation (`0`/`90`/`180`/`270`°) so models like `goblin_treasure.bbmodel` render their textures properly instead of scrambled.
- **Goblin Behaviors (`GoblinMobEntity.java`, `SushirpgEntities.java`):**
  - `ARCHER`: Uses `RangedAttackGoal` to shoot real `Arrow` projectiles with the `shoot` animation (no melee).
  - `SHAMAN`: Uses `RangedAttackGoal` with the `cast` animation, fires a witch-particle magic bolt (5 magic dmg + Slowness + Poison), and heals nearby injured allied goblins (`+6 HP` with happy villager particles).
  - `KING`: Periodically performs an `attack2` AoE shockwave slam (14 damage + knockback + explosion/cloud particles).
- **Animation Timing (`GoblinBbRenderer.java`):** Synced `DATA_ACTION_DURATION` so longer animations (`shoot`, `cast`, `attack2`) play accurately from start to finish instead of being cut off at 16 ticks.
