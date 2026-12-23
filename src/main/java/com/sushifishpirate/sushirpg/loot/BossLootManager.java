package com.sushifishpirate.sushirpg.loot;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.sushifishpirate.sushirpg.Sushirpg;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Manages JSON-configurable boss loot tables for dropped dungeon coffers.
 */
public final class BossLootManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String, List<LootEntry>> LOOT_TABLES = new HashMap<>();

    public record LootEntry(String itemId, int minCount, int maxCount, int weight, String displayName) {}

    private BossLootManager() {}

    public static Set<String> getAvailableDropKeys() {
        return LOOT_TABLES.keySet();
    }

    public static void load() {
        LOOT_TABLES.clear();
        File configDir = FabricLoader.getInstance().getConfigDir().resolve("sushirpg").toFile();
        if (!configDir.exists()) {
            configDir.mkdirs();
        }

        File lootFile = new File(configDir, "boss_loot_tables.json");
        if (!lootFile.exists()) {
            createDefaultLootFile(lootFile);
        }

        try (FileReader reader = new FileReader(lootFile, StandardCharsets.UTF_8)) {
            Type type = new TypeToken<Map<String, List<LootEntry>>>(){}.getType();
            Map<String, List<LootEntry>> loaded = GSON.fromJson(reader, type);
            if (loaded != null) {
                LOOT_TABLES.putAll(loaded);
            }
            Sushirpg.LOGGER.info("Loaded {} boss loot tables from {}", LOOT_TABLES.size(), lootFile.getName());
        } catch (Exception e) {
            Sushirpg.LOGGER.error("Failed to load boss loot tables: {}", e.getMessage(), e);
        }
    }

    private static void createDefaultLootFile(File file) {
        Map<String, List<LootEntry>> defaults = new HashMap<>();

        // 10 custom items in the Riftwake loot table
        List<LootEntry> riftwake = new ArrayList<>();
        riftwake.add(new LootEntry("minecraft:enchanted_golden_apple", 1, 2, 20, "God Apple"));
        riftwake.add(new LootEntry("minecraft:diamond_sword", 1, 1, 40, "Abyssal Edge"));
        riftwake.add(new LootEntry("minecraft:totem_of_undying", 1, 1, 25, "Totem of Immortality"));
        riftwake.add(new LootEntry("minecraft:netherite_ingot", 1, 3, 30, "Rift Ingot"));
        riftwake.add(new LootEntry("minecraft:ender_pearl", 4, 12, 60, "Rift Shards"));
        riftwake.add(new LootEntry("minecraft:emerald", 8, 24, 70, "Onyx Jewels"));
        riftwake.add(new LootEntry("minecraft:golden_apple", 2, 5, 50, "Cursed Apple"));
        riftwake.add(new LootEntry("minecraft:bow", 1, 1, 45, "Riftwake Longbow"));
        riftwake.add(new LootEntry("minecraft:crossbow", 1, 1, 40, "Abyssal Arbalest"));
        riftwake.add(new LootEntry("sushirpg:wooden_dagger", 1, 1, 50, "Assassin's Dirk"));

        defaults.put("riftwake", riftwake);

        try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8)) {
            GSON.toJson(defaults, writer);
            Sushirpg.LOGGER.info("Created default boss loot table at {}", file.getAbsolutePath());
        } catch (Exception e) {
            Sushirpg.LOGGER.error("Could not write default boss loot table: {}", e.getMessage(), e);
        }
    }

    /**
     * Rolls 3 distinct rewards from the specified loot table without duplicates.
     */
    public static List<ItemStack> rollDrops(String chestKey, int count) {
        List<LootEntry> table = LOOT_TABLES.get(chestKey.toLowerCase(Locale.ROOT));
        if (table == null || table.isEmpty()) {
            table = LOOT_TABLES.get("riftwake");
        }
        if (table == null || table.isEmpty()) {
            return List.of(new ItemStack(Items.DIAMOND, 3));
        }

        List<LootEntry> pool = new ArrayList<>(table);
        Collections.shuffle(pool);

        List<ItemStack> rolled = new ArrayList<>();
        Random random = new Random();

        int target = Math.min(count, pool.size());
        for (int i = 0; i < target; i++) {
            LootEntry entry = pool.get(i);
            try {
                Identifier id = Identifier.parse(entry.itemId());
                Item item = BuiltInRegistries.ITEM.getValue(id);
                if (item != null && item != Items.AIR) {
                    int qty = entry.minCount() + random.nextInt(Math.max(1, entry.maxCount() - entry.minCount() + 1));
                    rolled.add(new ItemStack(item, qty));
                }
            } catch (Exception ignored) {}
        }

        return rolled;
    }
}
