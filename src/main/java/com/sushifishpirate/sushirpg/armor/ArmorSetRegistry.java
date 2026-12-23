package com.sushifishpirate.sushirpg.armor;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.item.RpgItemRarity;
import com.sushifishpirate.sushirpg.rpgclass.RpgClass;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Loads armor set definitions from data/sushirpg/armor_sets.json
 */
public final class ArmorSetRegistry {

    private static final Map<String, ArmorSetDefinition> BY_NAME = new LinkedHashMap<>();
    private static final Map<Item, ArmorSetDefinition> BY_ITEM = new HashMap<>();
    private static final Map<Item, ArmorStats> STATS_BY_ITEM = new HashMap<>();

    private ArmorSetRegistry() {}

    public static void load() {
        BY_NAME.clear();
        BY_ITEM.clear();
        STATS_BY_ITEM.clear();

        try (InputStream is = ArmorSetRegistry.class.getResourceAsStream("/data/sushirpg/armor_sets.json")) {
            if (is == null) {
                Sushirpg.LOGGER.error("armor_sets.json not found on classpath!");
                return;
            }
            JsonObject root = JsonParser.parseReader(new InputStreamReader(is, StandardCharsets.UTF_8)).getAsJsonObject();

            for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
                String setId = entry.getKey();
                JsonObject obj = entry.getValue().getAsJsonObject();

                String displayName = obj.get("display_name").getAsString();
                RpgClass rpgClass = RpgClass.fromString(obj.get("class").getAsString());
                RpgItemRarity rarity = RpgItemRarity.valueOf(obj.get("rarity").getAsString().toUpperCase(Locale.ROOT));
                String armorType = obj.get("armor_type").getAsString();
                String setBonus = obj.get("set_bonus").getAsString();
                List<String> loreLines = new ArrayList<>();
                if (obj.has("lore_lines")) {
                    for (JsonElement lineEl : obj.getAsJsonArray("lore_lines")) {
                        loreLines.add(lineEl.getAsString());
                    }
                } else if (obj.has("lore")) {
                    loreLines.add(obj.get("lore").getAsString());
                }

                List<Item> pieces = new ArrayList<>();
                for (JsonElement pieceEl : obj.getAsJsonArray("pieces")) {
                    String pieceId = pieceEl.getAsString();
                    Identifier id = Sushirpg.id(pieceId);
                    Item item = BuiltInRegistries.ITEM.getValue(id);
                    if (item != null) {
                        pieces.add(item);
                    } else {
                        Sushirpg.LOGGER.warn("Armor set '{}' references unknown item: {}", setId, pieceId);
                    }
                }

                ArmorSetDefinition def = new ArmorSetDefinition(setId, displayName, rpgClass, rarity, armorType, setBonus, List.copyOf(loreLines), List.copyOf(pieces));
                BY_NAME.put(setId, def);
                for (Item piece : pieces) {
                    BY_ITEM.put(piece, def);
                }

                // Parse piece stats if present
                if (obj.has("stats")) {
                    JsonObject statsObj = obj.getAsJsonObject("stats");
                    for (String pieceType : List.of("helmet", "chestplate", "leggings", "boots")) {
                        if (statsObj.has(pieceType)) {
                            JsonObject pStats = statsObj.getAsJsonObject(pieceType);
                            Identifier id = Sushirpg.id(setId + "_" + pieceType);
                            Item item = BuiltInRegistries.ITEM.getValue(id);
                            if (item != null) {
                                ArmorStats stats = new ArmorStats(
                                        pStats.has("health") ? pStats.get("health").getAsInt() : 0,
                                        pStats.has("defence") ? pStats.get("defence").getAsInt() : 0,
                                        pStats.has("strength") ? pStats.get("strength").getAsInt() : 0,
                                        pStats.has("crit_damage") ? pStats.get("crit_damage").getAsInt() : 0,
                                        pStats.has("crit_chance") ? pStats.get("crit_chance").getAsInt() : 0,
                                        pStats.has("evasion") ? pStats.get("evasion").getAsInt() : 0,
                                        pStats.has("intelligence") ? pStats.get("intelligence").getAsInt() : 0,
                                        pStats.has("movement_speed") ? pStats.get("movement_speed").getAsInt() : 0
                                );
                                STATS_BY_ITEM.put(item, stats);
                            }
                        }
                    }
                }
            }

            Sushirpg.LOGGER.info("Loaded {} armor sets ({} items mapped).", BY_NAME.size(), BY_ITEM.size());
        } catch (Exception e) {
            Sushirpg.LOGGER.error("Failed to load armor_sets.json: {}", e.getMessage(), e);
        }
    }

    public static ArmorSetDefinition getSetForItem(Item item) {
        return BY_ITEM.get(item);
    }

    public static ArmorStats getStatsForItem(Item item) {
        return STATS_BY_ITEM.getOrDefault(item, ArmorStats.EMPTY);
    }

    public static ArmorSetDefinition getSet(String id) {
        return BY_NAME.get(id);
    }

    public static Collection<ArmorSetDefinition> allSets() {
        return Collections.unmodifiableCollection(BY_NAME.values());
    }

    public static List<ArmorSetDefinition> setsForClass(RpgClass rpgClass) {
        List<ArmorSetDefinition> result = new ArrayList<>();
        for (ArmorSetDefinition def : BY_NAME.values()) {
            if (def.rpgClass() == rpgClass) result.add(def);
        }
        return result;
    }
}
