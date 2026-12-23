package com.sushifishpirate.sushirpg.stats;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.level.PlayerLevelData;
import com.sushifishpirate.sushirpg.network.AllocateStatPayload;
import com.sushifishpirate.sushirpg.network.SyncStatsPayload;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.resources.Identifier;

/**
 * Server-side authority for the RPG Stats system.
 *
 * - On join/respawn: recalculates available points = level - totalSpent, syncs to client.
 * - Handles C2S AllocateStatPayload: validates, allocates, applies attribute modifiers, syncs.
 * - Applies stat effects to vanilla attributes where applicable (Health, etc.).
 */
public final class PlayerStatsManager {

    // Attribute modifier IDs (stable per stat)
    private static final Identifier MOD_HEALTH = Sushirpg.id("stats_health_bonus");
    private static final Identifier MOD_ATTACK = Sushirpg.id("stats_attack_bonus");

    private PlayerStatsManager() {}

    public static void register() {
        // Sync stats on join
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.player;
            recalcAvailablePoints(player);
            applyAttributeModifiers(player);
            syncToClient(player);
        });

        // Re-sync after respawn
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            recalcAvailablePoints(newPlayer);
            applyAttributeModifiers(newPlayer);
            syncToClient(newPlayer);
        });

        // Handle C2S stat allocation
        ServerPlayNetworking.registerGlobalReceiver(AllocateStatPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                allocateStat(player, PlayerStatsData.StatType.fromOrdinal(payload.statOrdinal()));
            });
        });
    }

    /**
     * Recalculates availablePoints = playerLevel - totalSpentPoints.
     * Called on join, respawn, and level-up.
     */
    public static void recalcAvailablePoints(ServerPlayer player) {
        PlayerLevelData.LevelProgress levelData = PlayerLevelData.get(player);
        PlayerStatsData.StatsSnapshot stats = PlayerStatsData.get(player);

        // Minimum 1 point to start with, plus 1 point per level gained
        int earnedPoints = Math.max(1, levelData.level());
        int available = Math.max(0, earnedPoints - stats.totalSpent());
        if (available != stats.availablePoints()) {
            PlayerStatsData.set(player, stats.withAvailablePoints(available));
        }
    }

    /**
     * Attempts to allocate 1 stat point into the given stat type.
     */
    public static void allocateStat(ServerPlayer player, PlayerStatsData.StatType type) {
        recalcAvailablePoints(player);
        PlayerStatsData.StatsSnapshot stats = PlayerStatsData.get(player);

        if (stats.availablePoints() <= 0) {
            Sushirpg.LOGGER.warn("Player {} tried to allocate stat {} but has 0 available points!", player.getScoreboardName(), type);
            syncToClient(player);
            return;
        }

        PlayerStatsData.StatsSnapshot updated = stats.withAllocated(type);
        PlayerStatsData.set(player, updated);

        applyAttributeModifiers(player);
        syncToClient(player);
        Sushirpg.LOGGER.info("Player {} successfully allocated point into {}. Remaining points: {}",
                player.getScoreboardName(), type, updated.availablePoints());
    }

    /**
     * Applies Health and Attack Damage attribute modifiers based on current stat allocations.
     */
    public static void applyAttributeModifiers(ServerPlayer player) {
        PlayerStatsData.StatsSnapshot stats = PlayerStatsData.get(player);

        // Health: +2 max HP per point allocated to Health
        AttributeInstance healthAttr = player.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            healthAttr.removeModifier(MOD_HEALTH);
            if (stats.health() > 0) {
                healthAttr.addPermanentModifier(new AttributeModifier(
                        MOD_HEALTH, stats.health() * 2.0, AttributeModifier.Operation.ADD_VALUE));
            }
        }

        // Strength: +1 attack damage per point allocated to Strength
        AttributeInstance attackAttr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackAttr != null) {
            attackAttr.removeModifier(MOD_ATTACK);
            if (stats.strength() > 0) {
                attackAttr.addPermanentModifier(new AttributeModifier(
                        MOD_ATTACK, stats.strength() * 1.0, AttributeModifier.Operation.ADD_VALUE));
            }
        }
    }

    /**
     * Sends the full stats snapshot to the client.
     */
    public static void syncToClient(ServerPlayer player) {
        if (player.connection == null) return;

        PlayerStatsData.StatsSnapshot stats = PlayerStatsData.get(player);
        PlayerLevelData.LevelProgress levelData = PlayerLevelData.get(player);

        ServerPlayNetworking.send(player, new SyncStatsPayload(
                stats.health(),
                stats.strength(),
                stats.critDamage(),
                stats.critChance(),
                stats.evasion(),
                stats.intelligence(),
                stats.defence(),
                stats.availablePoints(),
                levelData.level()
        ));
    }

    /**
     * Called from PlayerLevelManager when a player levels up — grants +1 available point and syncs.
     */
    public static void onLevelUp(ServerPlayer player) {
        recalcAvailablePoints(player);
        syncToClient(player);
    }
}
