package com.sushifishpirate.sushirpg.npc;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;

import java.util.List;
import java.util.UUID;

/**
 * Deterministic helper that identifies 30% of villagers as Quest Givers
 * and assigns them thematic names and quests based on their profession.
 */
public final class NpcQuestData {

    public static final String TAG_COMPLETED = "sushirpg:quest_completed";

    private NpcQuestData() {}

    /** Exactly 30% chance per villager, unless they have already completed their quest. */
    public static boolean isQuestGiver(Villager villager) {
        if (villager.entityTags().contains(TAG_COMPLETED)) {
            return false;
        }
        UUID uuid = villager.getUUID();
        // 30% chance per villager (0..29 out of 100)
        return (Math.abs(uuid.getLeastSignificantBits() % 100)) < 30;
    }

    /** Returns an authentic RPG name for the villager based on their profession. */
    public static String getNpcName(Villager villager) {
        String prof = getProfessionId(villager);
        long seed = Math.abs(villager.getUUID().getMostSignificantBits());

        return switch (prof) {
            case "farmer" -> pick(seed, List.of("Farmer Cedric", "Farmer Arlo", "Farmer Jonas", "Old Man Silas"));
            case "butcher" -> pick(seed, List.of("Butcher Bruno", "Meatmaster Hank", "Butcher Tobias", "Garth the Carver"));
            case "weaponsmith", "armorer", "toolsmith" -> pick(seed, List.of("Blacksmith Torvald", "Smithy Brock", "Forge Master Roger", "Ironhand Donald"));
            case "fletcher" -> pick(seed, List.of("Fletcher Robin", "Hunter Finn", "Bowyer Patrick", "Scout Hawkeye"));
            case "cleric" -> pick(seed, List.of("Elder Lucas", "Father Alistair", "Priest Matthew", "Monk Bennett"));
            case "fisherman" -> pick(seed, List.of("Fisherman Jonah", "Captain Finnigan", "Sailor Barnaby", "Old Salt Murphy"));
            case "shepherd" -> pick(seed, List.of("Shepherd Bram", "Woolman Caleb", "Herder Felix", "Shepherd Colin"));
            case "librarian" -> pick(seed, List.of("Scholar Walter", "Archivist Gary", "Librarian Francis", "Master Elwin"));
            default -> pick(seed, List.of("Villager Barnaby", "Townsman Douglas", "Wanderer Liam", "Alderman Cedric"));
        };
    }

    /** Returns the quest ID assigned to this villager based on their profession. */
    public static String getAssignedQuestId(Villager villager) {
        String prof = getProfessionId(villager);
        long seed = Math.abs(villager.getUUID().getMostSignificantBits());

        return switch (prof) {
            case "farmer" -> "zombie1";          // Zombies trampling crops
            case "fletcher" -> "skeleton1";      // Skeletons in the forest
            case "butcher" -> "creeper1";        // Creepers threatening cattle
            case "weaponsmith", "armorer", "toolsmith" -> "spider1"; // Spiders in the mine
            case "cleric" -> "first_blood";      // Undead evil to be purged
            case "fisherman", "shepherd" -> pick(seed, List.of("zombie1", "spider1", "creeper1"));
            default -> pick(seed, List.of("zombie1", "skeleton1", "creeper1", "spider1", "first_blood"));
        };
    }

    public static String getProfessionId(Villager villager) {
        try {
            VillagerProfession profession = villager.getVillagerData().profession().value();
            return BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession).getPath();
        } catch (Exception e) {
            return "none";
        }
    }

    private static String pick(long seed, List<String> list) {
        int index = (int) (seed % list.size());
        return list.get(index);
    }
}
