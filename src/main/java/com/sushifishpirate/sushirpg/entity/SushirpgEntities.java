package com.sushifishpirate.sushirpg.entity;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Registers all custom entity types for Sushi RPG.
 */
public final class SushirpgEntities {

    // ── Goblin Pack 3D Mobs ─────────────────────────────────────────────────
    public static final EntityType<GoblinMobEntity> GOBLIN_ARCHER = registerMob("goblin_archer",
            (type, level) -> new GoblinMobEntity(type, level, "shoot", GoblinMobEntity.Behavior.ARCHER), 0.7F, 1.5F, 1.25F);

    public static final EntityType<GoblinMobEntity> GOBLIN_CLUB = registerMob("goblin_club",
            (type, level) -> new GoblinMobEntity(type, level, "melee", GoblinMobEntity.Behavior.MELEE), 0.75F, 1.55F, 1.3F);

    public static final EntityType<GoblinMobEntity> GOBLIN_SWORD = registerMob("goblin_sword",
            (type, level) -> new GoblinMobEntity(type, level, "melee", GoblinMobEntity.Behavior.MELEE), 0.75F, 1.55F, 1.3F);

    public static final EntityType<GoblinMobEntity> GOBLIN_SHAMAN = registerMob("goblin_shaman",
            (type, level) -> new GoblinMobEntity(type, level, "cast", GoblinMobEntity.Behavior.SHAMAN), 0.75F, 1.7F, 1.4F);

    public static final EntityType<GoblinMobEntity> GOBLIN_KING = registerMob("goblin_king",
            (type, level) -> new GoblinMobEntity(type, level, "attack", GoblinMobEntity.Behavior.KING), 1.95F, 3.89F, 3.21F);

    public static final EntityType<GoblinMobEntity> GOBLIN_TREASURE = registerMob("goblin_treasure",
            (type, level) -> new GoblinMobEntity(type, level, "idle", GoblinMobEntity.Behavior.TREASURE), 0.85F, 1.3F, 1.0F);

    public static final EntityType<GoblinMobEntity> GOBLIN_UNDEAD = registerMob("goblin_undead",
            (type, level) -> new GoblinMobEntity(type, level, "melee", GoblinMobEntity.Behavior.MELEE), 0.7F, 1.5F, 1.25F);

    // ── NPCs ────────────────────────────────────────────────────────────────
    public static final EntityType<AdamNpcEntity> ADAM_NPC = registerMob("adam_npc",
            AdamNpcEntity::new, 0.6F, 1.8F, 1.62F);
    public static final EntityType<SebastianNpcEntity> SEBASTIAN_NPC = registerMob("sebastian_npc",
            SebastianNpcEntity::new, 0.6F, 1.8F, 1.62F);
    public static final EntityType<CustomNpcEntity> CUSTOM_NPC = registerMob("custom_npc",
            CustomNpcEntity::new, 0.6F, 1.8F, 1.62F);
    public static final EntityType<MageBossEntity> MAGE_BOSS = registerMob("mage_boss",
            MageBossEntity::new, 0.8F, 2.2F, 1.9F);

    // ── Bosses ──────────────────────────────────────────────────────────────
    public static final EntityType<WildfireBossEntity> WILDFIRE_BOSS = registerMob("wildfire_boss",
            WildfireBossEntity::new, 1.9F, 3.2F, 2.7F);

    // ── Wildfire Boss Projectiles ───────────────────────────────────────────
    public static final EntityType<com.sushifishpirate.sushirpg.entity.projectile.FlameOrbEntity> FLAME_ORB =
            registerProjectile("flame_orb", com.sushifishpirate.sushirpg.entity.projectile.FlameOrbEntity::new, 0.6F, 0.6F);

    public static final EntityType<com.sushifishpirate.sushirpg.entity.projectile.MagmaSpearEntity> MAGMA_SPEAR =
            registerProjectile("magma_spear", com.sushifishpirate.sushirpg.entity.projectile.MagmaSpearEntity::new, 0.5F, 0.5F);

    public static final EntityType<com.sushifishpirate.sushirpg.entity.projectile.BlazingDiscEntity> BLAZING_DISC =
            registerProjectile("blazing_disc", com.sushifishpirate.sushirpg.entity.projectile.BlazingDiscEntity::new, 0.7F, 0.3F);

    // ── Dungeon Portal ──────────────────────────────────────────────────────
    public static final EntityType<com.sushifishpirate.sushirpg.dungeon.DungeonPortalEntity> DUNGEON_PORTAL =
            registerProjectile("dungeon_portal", com.sushifishpirate.sushirpg.dungeon.DungeonPortalEntity::new, 1.5F, 2.8F);

    // ── Shadowburst Effect ──────────────────────────────────────────────────
    public static final EntityType<ShadowburstEffectEntity> SHADOWBURST_EFFECT =
            registerProjectile("shadowburst_effect", ShadowburstEffectEntity::new, 1.0F, 1.0F);

    // ── Waypoint Beam ───────────────────────────────────────────────────────
    public static final EntityType<WaypointBeamEntity> WAYPOINT_BEAM =
            Registry.register(
                    BuiltInRegistries.ENTITY_TYPE,
                    Sushirpg.id("waypoint_beam"),
                    EntityType.Builder.<WaypointBeamEntity>of(WaypointBeamEntity::new, MobCategory.MISC)
                            .sized(0.2F, 0.2F)
                            .clientTrackingRange(64)
                            .updateInterval(20)
                            .build(ResourceKey.create(Registries.ENTITY_TYPE, Sushirpg.id("waypoint_beam")))
            );

    private static <T extends net.minecraft.world.entity.Entity> EntityType<T> registerProjectile(String idPath,
                                                                                                  EntityType.EntityFactory<T> factory,
                                                                                                  float width, float height) {
        return Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                Sushirpg.id(idPath),
                EntityType.Builder.<T>of(factory, MobCategory.MISC)
                        .sized(width, height)
                        .clientTrackingRange(4)
                        .updateInterval(10)
                        .build(ResourceKey.create(Registries.ENTITY_TYPE, Sushirpg.id(idPath)))
        );
    }

    private static <T extends Monster> EntityType<T> registerMob(String idPath,
                                                                 EntityType.EntityFactory<T> factory,
                                                                 float width, float height, float eyeHeight) {
        return Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                Sushirpg.id(idPath),
                FabricEntityType.Builder.<T>createMob(
                        factory,
                        MobCategory.MONSTER,
                        mob -> mob.spawnPlacement(
                                SpawnPlacementTypes.ON_GROUND,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                Monster::checkMonsterSpawnRules
                        )
                ).sized(width, height)
                 .eyeHeight(eyeHeight)
                 .clientTrackingRange(8)
                 .build(ResourceKey.create(Registries.ENTITY_TYPE, Sushirpg.id(idPath)))
        );
    }

    /** Call from {@link Sushirpg#onInitialize()} to register all attributes & spawns. */
    public static void register() {
        // Goblin Pack Attributes (damage -30% more)
        FabricDefaultAttributeRegistry.register(GOBLIN_ARCHER, GoblinMobEntity.createStats(26.0, 1.89, 0.28, 24.0));
        FabricDefaultAttributeRegistry.register(GOBLIN_CLUB, GoblinMobEntity.createStats(36.4, 2.59875, 0.27, 20.0));
        FabricDefaultAttributeRegistry.register(GOBLIN_SWORD, GoblinMobEntity.createStats(33.8, 2.835, 0.29, 20.0));
        FabricDefaultAttributeRegistry.register(GOBLIN_SHAMAN, GoblinMobEntity.createStats(31.2, 2.3625, 0.25, 24.0));
        FabricDefaultAttributeRegistry.register(GOBLIN_KING, GoblinMobEntity.createStats(168.0, 3.78, 0.24, 28.0));
        FabricDefaultAttributeRegistry.register(GOBLIN_TREASURE, GoblinMobEntity.createStats(45.5, 0.0, 0.34, 16.0));
        FabricDefaultAttributeRegistry.register(GOBLIN_UNDEAD, GoblinMobEntity.createStats(28.6, 2.3625, 0.26, 20.0));

        // NPCs & Bosses
        FabricDefaultAttributeRegistry.register(ADAM_NPC, AdamNpcEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(SEBASTIAN_NPC, SebastianNpcEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(CUSTOM_NPC, CustomNpcEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(MAGE_BOSS, MageBossEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(WILDFIRE_BOSS, WildfireBossEntity.createAttributes());

        // Natural overworld spawning disabled so Valehart stays a safe area.
        // Mobs only spawn when triggered by quests, cutscenes, dungeons, or commands.

        Sushirpg.LOGGER.info("Registered Goblin Pack 3D mobs, NPCs, and bosses (natural spawns disabled).");
    }

    private SushirpgEntities() {}
}
