package com.sushifishpirate.sushirpg.dungeon;

import java.util.Arrays;
import java.util.List;

/**
 * Difficulty tiers for Sushi RPG Dungeons (E through S).
 */
public enum DungeonTier {
    E("Tier-E", "§a", 0x55FF55, 4, 1.0F, 1.0F),
    D("Tier-D", "§b", 0x55FFFF, 6, 1.3F, 1.2F),
    C("Tier-C", "§e", 0xFFFF55, 8, 1.6F, 1.4F),
    B("Tier-B", "§6", 0xFFAA00, 10, 2.0F, 1.7F),
    A("Tier-A", "§c", 0xFF5555, 12, 2.6F, 2.1F),
    S("Tier-S", "§4§l", 0xAA0000, 15, 3.5F, 2.6F);

    public final String displayName;
    public final String colorCode;
    public final int colorRgb;
    public final int mobCount;
    public final float hpMultiplier;
    public final float dmgMultiplier;

    DungeonTier(String displayName, String colorCode, int colorRgb, int mobCount, float hpMultiplier, float dmgMultiplier) {
        this.displayName = displayName;
        this.colorCode = colorCode;
        this.colorRgb = colorRgb;
        this.mobCount = mobCount;
        this.hpMultiplier = hpMultiplier;
        this.dmgMultiplier = dmgMultiplier;
    }

    public static DungeonTier fromString(String input) {
        if (input == null) return null;
        String clean = input.trim().toUpperCase().replace("TIER-", "").replace("TIER_", "");
        for (DungeonTier tier : values()) {
            if (tier.name().equals(clean)) {
                return tier;
            }
        }
        return null;
    }

    public static List<String> getAllNames() {
        return Arrays.stream(values()).map(t -> t.displayName).toList();
    }
}
