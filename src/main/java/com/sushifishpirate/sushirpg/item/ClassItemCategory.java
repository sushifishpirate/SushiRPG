package com.sushifishpirate.sushirpg.item;

import com.sushifishpirate.sushirpg.rpgclass.RpgClass;
import java.util.*;

/**
 * Class-specific item categories.
 * Each category belongs to exactly one RpgClass (or GENERIC for all).
 * A player can only equip/use items whose category belongs to their class (or GENERIC).
 */
public enum ClassItemCategory {

    // ── Assassin ────────────────────────────────────────────────
    UMBRAL      ("Umbral",       RpgClass.ASSASSIN, Type.ARMOR),
    DAGGER      ("Dagger",       RpgClass.ASSASSIN, Type.WEAPON),
    CLOAK       ("Cloak",        RpgClass.ASSASSIN, Type.ACCESSORY),

    // ── Mage ───────────────────────────────────────────────────
    ARCANIST    ("Arcanist",     RpgClass.MAGE,     Type.ARMOR),
    STAFF       ("Staff",        RpgClass.MAGE,     Type.WEAPON),
    WAND        ("Wand",         RpgClass.MAGE,     Type.WEAPON),
    TOME        ("Tome",         RpgClass.MAGE,     Type.ACCESSORY),
    GRIMOIRE    ("Grimoire",     RpgClass.MAGE,     Type.ACCESSORY),

    // ── Warrior ────────────────────────────────────────────────
    VANGUARD    ("Vanguard",     RpgClass.WARRIOR,  Type.ARMOR),
    BROADSWORD  ("Broadsword",   RpgClass.WARRIOR,  Type.WEAPON),
    BATTLEAXE   ("Battleaxe",    RpgClass.WARRIOR,  Type.WEAPON),

    // ── Tank ───────────────────────────────────────────────────
    JUGGERNAUT  ("Juggernaut",   RpgClass.TANK,     Type.ARMOR),
    MACE        ("Mace",         RpgClass.TANK,     Type.WEAPON),
    WARHAMMER   ("Warhammer",    RpgClass.TANK,     Type.WEAPON),
    GREATSHIELD ("Greatshield",  RpgClass.TANK,     Type.ACCESSORY),
    TOWER_SHIELD("Tower Shield", RpgClass.TANK,     Type.ACCESSORY),

    // ── Archer ─────────────────────────────────────────────────
    RANGER      ("Ranger",       RpgClass.ARCHER,   Type.ARMOR),
    SHORTBOW    ("Shortbow",     RpgClass.ARCHER,   Type.WEAPON),
    LONGBOW     ("Longbow",      RpgClass.ARCHER,   Type.WEAPON),
    QUIVER      ("Quiver",       RpgClass.ARCHER,   Type.ACCESSORY),

    // ── Generic (usable by everyone) ───────────────────────────
    GENERIC     ("Generic",      null,              Type.GENERIC);

    /** Sub-type within a class category. */
    public enum Type { ARMOR, WEAPON, ACCESSORY, GENERIC }

    private final String displayName;
    private final RpgClass ownerClass;
    private final Type type;

    ClassItemCategory(String displayName, RpgClass ownerClass, Type type) {
        this.displayName = displayName;
        this.ownerClass = ownerClass;
        this.type = type;
    }

    public String displayName() { return displayName; }
    public RpgClass ownerClass() { return ownerClass; }
    public Type type() { return type; }

    /** True if this category is class-locked (not GENERIC). */
    public boolean isClassLocked() { return ownerClass != null; }

    // ── Lookup helpers ─────────────────────────────────────────

    private static final Map<RpgClass, List<ClassItemCategory>> BY_CLASS = new EnumMap<>(RpgClass.class);

    static {
        for (ClassItemCategory cat : values()) {
            if (cat.ownerClass != null) {
                BY_CLASS.computeIfAbsent(cat.ownerClass, k -> new ArrayList<>()).add(cat);
            }
        }
    }

    /** All categories belonging to a given class. */
    public static List<ClassItemCategory> forClass(RpgClass rpgClass) {
        return BY_CLASS.getOrDefault(rpgClass, List.of());
    }
}
