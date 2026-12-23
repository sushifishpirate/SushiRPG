package com.sushifishpirate.sushirpg.rpgclass;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Registry of all RPG class definitions. */
public final class RpgClassRegistry {

    private static final Map<RpgClass, RpgClassDef> CLASSES = new LinkedHashMap<>();
    private static final List<RpgClassDef> ORDERED = new ArrayList<>();

    private RpgClassRegistry() {
    }

    public static void register() {
        add(new RpgClassDef(
                RpgClass.WARRIOR, "Warrior",
                "Born for the frontlines. A balanced fighter with superior swordsmanship and tactical instincts honed through countless battles.",
                3, 4, 3, 2, 1,
                "Sword",
                "Battle Cry",
                "Let out a mighty war cry that boosts nearby allies' damage and grants yourself a temporary shield absorbing incoming hits.",
                0x3498DB, 0x1A5276
        ));
        add(new RpgClassDef(
                RpgClass.ARCHER, "Archer",
                "Masters of precision and patience. Strike down foes from afar with deadly accuracy before they can close the distance.",
                2, 3, 5, 1, 5,
                "Bow",
                "Rain of Arrows",
                "Fires a volley of arrows into the sky that rain down on enemies, dealing damage over time in a wide area.",
                0x2ECC71, 0x1E8449
        ));
        add(new RpgClassDef(
                RpgClass.MAGE, "Mage",
                "Wielders of forbidden arcane power. Devastate the battlefield with devastating spells that can turn the tide of any conflict.",
                1, 5, 2, 4, 4,
                "Staff",
                "Arcane Nova",
                "Unleashes a devastating burst of arcane energy, dealing massive damage to all enemies nearby and slowing their movement.",
                0x9B59B6, 0x6C3483
        ));
        add(new RpgClassDef(
                RpgClass.ASSASSIN, "Assassin",
                "Silent and lethal. Strike from the shadows with deadly precision, vanishing before your enemies can even react.",
                1, 4, 5, 1, 2,
                "Daggers",
                "Shadow Veil",
                "Vanish into a cloud of smoke, blinding nearby enemies. Gain greatly increased speed and your next strike deals critical damage.",
                0xE74C3C, 0x922B21
        ));
        add(new RpgClassDef(
                RpgClass.TANK, "Tank",
                "An immovable wall of iron and fury. Absorb devastating blows, protect your allies, and crush those who dare approach.",
                5, 2, 1, 3, 1,
                "Mace & Shield",
                "Fortress Slam",
                "Leap forward and slam the ground with tremendous force, dealing area damage and reducing enemy attack speed.",
                0x1ABC9C, 0x0E6655
        ));
    }

    private static void add(RpgClassDef def) {
        CLASSES.put(def.rpgClass(), def);
        ORDERED.add(def);
    }

    public static RpgClassDef get(RpgClass rpgClass) {
        return CLASSES.get(rpgClass);
    }

    public static List<RpgClassDef> all() {
        return List.copyOf(ORDERED);
    }

    public static int count() {
        return ORDERED.size();
    }
}
