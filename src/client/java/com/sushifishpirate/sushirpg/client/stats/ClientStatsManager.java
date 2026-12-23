package com.sushifishpirate.sushirpg.client.stats;

import com.sushifishpirate.sushirpg.network.AllocateStatPayload;
import com.sushifishpirate.sushirpg.network.SyncStatsPayload;
import com.sushifishpirate.sushirpg.stats.PlayerStatsData.StatType;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * Client-side cached player stats and allocation network dispatcher.
 */
public final class ClientStatsManager {

    private static int health = 0;
    private static int strength = 0;
    private static int critDamage = 0;
    private static int critChance = 0;
    private static int evasion = 0;
    private static int intelligence = 0;
    private static int defence = 0;
    private static int availablePoints = 0;
    private static int playerLevel = 0;

    private ClientStatsManager() {}

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(SyncStatsPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                health = payload.health();
                strength = payload.strength();
                critDamage = payload.critDamage();
                critChance = payload.critChance();
                evasion = payload.evasion();
                intelligence = payload.intelligence();
                defence = payload.defence();
                availablePoints = payload.availablePoints();
                playerLevel = payload.playerLevel();
            });
        });
    }

    public static void allocate(StatType stat) {
        if (availablePoints > 0) {
            ClientPlayNetworking.send(new AllocateStatPayload(stat.ordinal()));
        }
    }

    public static int getStat(StatType type) {
        return switch (type) {
            case HEALTH -> health;
            case STRENGTH -> strength;
            case CRIT_DAMAGE -> critDamage;
            case CRIT_CHANCE -> critChance;
            case EVASION -> evasion;
            case INTELLIGENCE -> intelligence;
            case DEFENCE -> defence;
        };
    }

    /** Formatted display value representing the actual stat total */
    public static String getStatDisplayValue(StatType type) {
        return switch (type) {
            case HEALTH -> String.valueOf(20 + health * 2);
            case STRENGTH -> String.valueOf(strength);
            case CRIT_DAMAGE -> String.format("%.2fx", 1.50f + critDamage * 0.05f);
            case CRIT_CHANCE -> (5 + critChance) + "%";
            case EVASION -> evasion + "%";
            case INTELLIGENCE -> String.valueOf(intelligence);
            case DEFENCE -> String.valueOf(defence);
        };
    }

    public static int getHealth() { return health; }
    public static int getStrength() { return strength; }
    public static int getCritDamage() { return critDamage; }
    public static int getCritChance() { return critChance; }
    public static int getEvasion() { return evasion; }
    public static int getIntelligence() { return intelligence; }
    public static int getDefence() { return defence; }
    public static int getAvailablePoints() { return availablePoints; }
    public static int getPlayerLevel() { return playerLevel; }
}
