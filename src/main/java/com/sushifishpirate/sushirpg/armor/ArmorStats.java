package com.sushifishpirate.sushirpg.armor;

/**
 * Immutable RPG stats provided by an armor piece.
 *
 * Stats:
 * - health: Bonus Max HP (+X)
 * - defence: Flat Damage Reduction / Armor value (+X)
 * - strength: Melee Damage bonus (+X)
 * - critDamage: Critical Hit Damage bonus (+X%)
 * - critChance: Critical Hit Chance bonus (+X%)
 * - evasion: Dodge Chance bonus (+X%)
 * - intelligence: Magic damage & mana boost (+X)
 * - movementSpeed: Percentage speed boost (+X%)
 */
public record ArmorStats(
        int health,
        int defence,
        int strength,
        int critDamage,
        int critChance,
        int evasion,
        int intelligence,
        int movementSpeed
) {
    public static final ArmorStats EMPTY = new ArmorStats(0, 0, 0, 0, 0, 0, 0, 0);

    public boolean hasAny() {
        return health > 0 || defence > 0 || strength > 0 || critDamage > 0
                || critChance > 0 || evasion > 0 || intelligence > 0 || movementSpeed > 0;
    }
}
