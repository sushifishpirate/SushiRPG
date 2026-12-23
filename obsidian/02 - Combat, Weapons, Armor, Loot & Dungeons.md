# Combat, Weapons, Armor, Loot & Dungeons

## 1. Weapons (`weapon`)
- **51 Custom Weapons** (`SushirpgWeapons.java`, `WeaponDefinition.java`, `WeaponRegistry.java`):
  - **11 Daggers**, **10 Swords/Greatswords/Axes**, **10 Maces/Hammers**, **10 Bows/Crossbows**, **10 Wands/Staves**.
  - Custom textures in `assets/sushirpg/textures/item/` and item definitions in `assets/sushirpg/items/`.

## 2. Armor & Set Bonuses (`armor`)
- **30 Armor Sets (120 Pieces)** (`SushirpgArmorItems.java`, `ArmorStats.java`, `ArmorSetDefinition.java`, `ArmorSetRegistry.java`, `ArmorSetBonusManager.java`):
  - 6 tiers per class (Assassin, Warrior, Tank, Ranger, Mage), each with Helmet, Chestplate, Leggings, Boots and set bonuses.

## 3. Item Rarity & Custom Tooltips (`item`, `client/tooltip`)
- **Rarity System** (`RpgItemRarity.java`, `RpgItemRarityRegistry.java`, `RpgItemCategory.java`, `ClassItemCategory.java`, `ClassItemRegistry.java`).
- **Tooltips** (`RpgTooltipEnhancer.java`, `TooltipRarityMixin.java`, `TooltipRenderUtilMixin.java`): Custom rarity borders, stat breakdowns, and class requirement indicators.

## 4. Loot Crates, Keys & Chest Animations (`loot`, `animation`, `client/animation`)
- **Crates & Keys**: Common, Rare, Epic, Legendary Crates & Keys + Riftwake Heirloom Coffer (`LootChestManager.java`, `CrateLootTable.java`).
- **Animations**: `ClientChestAnimationHandler.java`, `TriggerChestAnimPayload.java`.

## 5. Custom Mobs, Boss & Dungeons (`entity`, `dungeon`, `client/entity`, `client/dungeon`)
- **11 Custom Mobs**: Goblin, Giant Rat, Viper, Wild Wolf, Bandit, Zombie, Skeleton, Crypt Spider, Green/Red/Blue Slimes + 4 Test Mobs (`TestMobEntity.java`).
- **Bosses**:
  - `WildfireBossEntity.java` (*Wildfire, The Infernal Sovereign*) with `WildfireBossModel.java`, `WildfireBossRenderer.java`, and `BossHealthOverlayMixin.java`.
  - `MageBossEntity.java` (`sushirpg:mage_boss` — *Mage*, 400 HP, 2 phases, `boss_mage.bbmodel` + `MageBossBbModel.java` + `MageBossRenderer.java`, skills: Blazing Barrage, Cryo Prison, Teleport Strike, Meteor of Doom).
- **Dungeons**: `DungeonManager.java`, `DungeonTier.java`, `DungeonPortalEntity.java`, `DungeonPortalModel.java`, `DungeonPortalRenderer.java`, `DungeonCutsceneManager.java`, `StartDungeonCutscenePayload.java`.
