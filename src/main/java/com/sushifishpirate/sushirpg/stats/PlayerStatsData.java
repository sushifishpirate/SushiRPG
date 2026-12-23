package com.sushifishpirate.sushirpg.stats;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sushifishpirate.sushirpg.Sushirpg;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerPlayer;

/**
 * Persistent storage for player RPG stat allocations.
 * Each level awards 1 stat point. Allocating a point to a stat costs 1 point.
 *
 * Stats:
 *   Health      – Replaces default Minecraft health. Base 20, +2 per point.
 *   Strength    – Increases melee damage. Base 0, +1 per point.
 *   CritDamage  – Bonus crit multiplier. Base 1.5x, +0.05x per point.
 *   CritChance  – Chance to critically strike. Base 5%, +1% per point.
 *   Evasion     – Chance to dodge a mob attack. Base 0%, +1% per point.
 *   Intelligence – Increases spell/mana ability damage & max mana. Base 0, +1 per point.
 *   Defence     – Flat damage reduction. Base 0, +1 per point.
 */
public final class PlayerStatsData {

    /**
     * Immutable record of allocated stat points and available (unspent) stat points.
     */
    public record StatsSnapshot(
            int health,
            int strength,
            int critDamage,
            int critChance,
            int evasion,
            int intelligence,
            int defence,
            int availablePoints
    ) {
        public static final StatsSnapshot DEFAULT = new StatsSnapshot(0, 0, 0, 0, 0, 0, 0, 0);

        public static final Codec<StatsSnapshot> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.optionalFieldOf("health", 0).forGetter(StatsSnapshot::health),
                Codec.INT.optionalFieldOf("strength", 0).forGetter(StatsSnapshot::strength),
                Codec.INT.optionalFieldOf("crit_damage", 0).forGetter(StatsSnapshot::critDamage),
                Codec.INT.optionalFieldOf("crit_chance", 0).forGetter(StatsSnapshot::critChance),
                Codec.INT.optionalFieldOf("evasion", 0).forGetter(StatsSnapshot::evasion),
                Codec.INT.optionalFieldOf("intelligence", 0).forGetter(StatsSnapshot::intelligence),
                Codec.INT.optionalFieldOf("defence", 0).forGetter(StatsSnapshot::defence),
                Codec.INT.optionalFieldOf("available_points", 0).forGetter(StatsSnapshot::availablePoints)
        ).apply(i, StatsSnapshot::new));

        /** Total stat points that have been spent. */
        public int totalSpent() {
            return health + strength + critDamage + critChance + evasion + intelligence + defence;
        }

        /** Create a new snapshot with one stat incremented and availablePoints decremented. */
        public StatsSnapshot withAllocated(StatType type) {
            if (availablePoints <= 0) return this;
            return switch (type) {
                case HEALTH       -> new StatsSnapshot(health + 1, strength, critDamage, critChance, evasion, intelligence, defence, availablePoints - 1);
                case STRENGTH     -> new StatsSnapshot(health, strength + 1, critDamage, critChance, evasion, intelligence, defence, availablePoints - 1);
                case CRIT_DAMAGE  -> new StatsSnapshot(health, strength, critDamage + 1, critChance, evasion, intelligence, defence, availablePoints - 1);
                case CRIT_CHANCE  -> new StatsSnapshot(health, strength, critDamage, critChance + 1, evasion, intelligence, defence, availablePoints - 1);
                case EVASION      -> new StatsSnapshot(health, strength, critDamage, critChance, evasion + 1, intelligence, defence, availablePoints - 1);
                case INTELLIGENCE -> new StatsSnapshot(health, strength, critDamage, critChance, evasion, intelligence + 1, defence, availablePoints - 1);
                case DEFENCE      -> new StatsSnapshot(health, strength, critDamage, critChance, evasion, intelligence, defence + 1, availablePoints - 1);
            };
        }

        /** New snapshot with updated available points. */
        public StatsSnapshot withAvailablePoints(int pts) {
            return new StatsSnapshot(health, strength, critDamage, critChance, evasion, intelligence, defence, pts);
        }
    }

    /**
     * The seven RPG stat types. Order matches the screen layout.
     */
    public enum StatType {
        HEALTH,
        STRENGTH,
        CRIT_DAMAGE,
        CRIT_CHANCE,
        EVASION,
        INTELLIGENCE,
        DEFENCE;

        public static StatType fromOrdinal(int ordinal) {
            StatType[] values = values();
            if (ordinal < 0 || ordinal >= values.length) return HEALTH;
            return values[ordinal];
        }
    }

    // ── Persistent attachment (survives death, saved to disk) ──

    private static final AttachmentType<StatsSnapshot> STATS_ATTACHMENT = AttachmentRegistry.create(
            Sushirpg.id("player_stats"),
            builder -> builder.persistent(StatsSnapshot.CODEC).copyOnDeath()
    );

    private PlayerStatsData() {}

    public static StatsSnapshot get(ServerPlayer player) {
        return player.getAttachedOrElse(STATS_ATTACHMENT, StatsSnapshot.DEFAULT);
    }

    public static void set(ServerPlayer player, StatsSnapshot snapshot) {
        player.setAttached(STATS_ATTACHMENT, snapshot);
    }
}
