package com.sushifishpirate.sushirpg.rpgclass;

/** The five player classes available in Sushi RPG. */
public enum RpgClass {
    ARCHER,
    MAGE,
    ASSASSIN,
    TANK,
    WARRIOR;

    public static RpgClass fromString(String name) {
        if (name == null || name.isEmpty()) return null;
        try {
            return valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
