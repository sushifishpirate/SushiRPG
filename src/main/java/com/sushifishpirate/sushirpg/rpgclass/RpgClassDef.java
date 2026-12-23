package com.sushifishpirate.sushirpg.rpgclass;

/**
 * Immutable definition of an RPG class with stats, ability info, and UI theme colors.
 *
 * @param rpgClass          the class enum value
 * @param displayName       human-readable name shown in UI (e.g. "Warrior")
 * @param description       flavor text describing the playstyle
 * @param defense           defense stat 0–5
 * @param attack            attack stat 0–5
 * @param agility           agility stat 0–5
 * @param support           support stat 0–5
 * @param range             range stat 0–5
 * @param weapon            primary weapon type (e.g. "Sword")
 * @param abilityName       name of the class's signature ability
 * @param abilityDesc       description of the ability
 * @param accentColor       primary UI accent color (RGB, no alpha)
 * @param darkAccent        darker shade for borders and backgrounds (RGB, no alpha)
 */
public record RpgClassDef(
        RpgClass rpgClass,
        String displayName,
        String description,
        int defense, int attack, int agility, int support, int range,
        String weapon,
        String abilityName,
        String abilityDesc,
        int accentColor,
        int darkAccent
) {
}
