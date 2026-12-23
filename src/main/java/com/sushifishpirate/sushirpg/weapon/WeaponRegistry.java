package com.sushifishpirate.sushirpg.weapon;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.armor.ArmorStats;
import com.sushifishpirate.sushirpg.item.ClassItemCategory;
import com.sushifishpirate.sushirpg.item.RpgItemRarity;
import com.sushifishpirate.sushirpg.rpgclass.RpgClass;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Loads weapon definitions from data/sushirpg/weapons.json
 * and provides lookup by Item or weapon ID.
 */
public final class WeaponRegistry {

    private static final Map<String, WeaponDefinition> BY_ID = new LinkedHashMap<>();
    private static final Map<Item, WeaponDefinition> BY_ITEM = new HashMap<>();

    private WeaponRegistry() {}

    public static void load() {
        BY_ID.clear();
        BY_ITEM.clear();

        try (InputStream is = WeaponRegistry.class.getResourceAsStream("/data/sushirpg/weapons.json")) {
            if (is == null) {
                Sushirpg.LOGGER.error("weapons.json not found on classpath!");
                return;
            }
            JsonObject root = JsonParser.parseReader(new InputStreamReader(is, StandardCharsets.UTF_8)).getAsJsonObject();

            for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
                String weaponId = entry.getKey();
                JsonObject obj = entry.getValue().getAsJsonObject();

                String displayName = obj.get("display_name").getAsString();
                RpgClass rpgClass = RpgClass.fromString(obj.get("class").getAsString());
                ClassItemCategory category = ClassItemCategory.valueOf(obj.get("category").getAsString().toUpperCase(Locale.ROOT));
                RpgItemRarity rarity = RpgItemRarity.valueOf(obj.get("rarity").getAsString().toUpperCase(Locale.ROOT));
                double damage = obj.get("damage").getAsDouble();
                double speed = obj.get("speed").getAsDouble();
                int durability = obj.get("durability").getAsInt();

                // Stats
                ArmorStats stats = ArmorStats.EMPTY;
                if (obj.has("stats")) {
                    JsonObject sObj = obj.getAsJsonObject("stats");
                    stats = new ArmorStats(
                            sObj.has("health") ? sObj.get("health").getAsInt() : 0,
                            sObj.has("defence") ? sObj.get("defence").getAsInt() : 0,
                            sObj.has("strength") ? sObj.get("strength").getAsInt() : 0,
                            sObj.has("crit_damage") ? sObj.get("crit_damage").getAsInt() : 0,
                            sObj.has("crit_chance") ? sObj.get("crit_chance").getAsInt() : 0,
                            sObj.has("evasion") ? sObj.get("evasion").getAsInt() : 0,
                            sObj.has("intelligence") ? sObj.get("intelligence").getAsInt() : 0,
                            sObj.has("movement_speed") ? sObj.get("movement_speed").getAsInt() : 0
                    );
                }

                // Lore
                List<String> loreLines = new ArrayList<>();
                if (obj.has("lore_lines")) {
                    for (JsonElement lEl : obj.getAsJsonArray("lore_lines")) {
                        loreLines.add(lEl.getAsString());
                    }
                }

                Identifier itemId = Sushirpg.id(weaponId);
                Item item = BuiltInRegistries.ITEM.getValue(itemId);

                WeaponDefinition def = new WeaponDefinition(
                        weaponId, displayName, rpgClass, category, rarity, damage, speed, durability, stats, List.copyOf(loreLines), item
                );

                BY_ID.put(weaponId, def);
                if (item != null) {
                    BY_ITEM.put(item, def);
                }
            }

            Sushirpg.LOGGER.info("Loaded {} RPG weapons.", BY_ID.size());
        } catch (Exception e) {
            Sushirpg.LOGGER.error("Failed to load weapons.json: {}", e.getMessage(), e);
        }
    }

    public static WeaponDefinition getWeapon(Item item) {
        return BY_ITEM.get(item);
    }

    public static WeaponDefinition getWeapon(String id) {
        return BY_ID.get(id);
    }

    public static Collection<WeaponDefinition> allWeapons() {
        return Collections.unmodifiableCollection(BY_ID.values());
    }
}
