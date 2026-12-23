package com.sushifishpirate.sushirpg.level;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.sushifishpirate.sushirpg.Sushirpg;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/**
 * Configuration mapping mob entity types to custom XP reward on kill.
 *
 * Stored at: config/sushirpg/mob_xp.json
 * If missing, automatically seeded with all Minecraft mobs mapped to 1 XP.
 */
public final class MobXpConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type MAP_TYPE = new TypeToken<Map<String, Long>>() {}.getType();
    private static final Map<Identifier, Long> XP_MAP = new HashMap<>();
    private static final long DEFAULT_XP = 1L;

    private MobXpConfig() {
    }

    public static void load() {
        XP_MAP.clear();
        Path configDir = FabricLoader.getInstance().getConfigDir().resolve("sushirpg");
        Path configFile = configDir.resolve("mob_xp.json");

        try {
            if (!Files.exists(configFile)) {
                Files.createDirectories(configDir);
                try (InputStream stream = Sushirpg.class.getResourceAsStream("/data/sushirpg/default_mob_xp.json")) {
                    if (stream != null) {
                        Files.copy(stream, configFile);
                    }
                }
            }

            if (Files.exists(configFile)) {
                try (Reader reader = Files.newBufferedReader(configFile, StandardCharsets.UTF_8)) {
                    Map<String, Long> loaded = GSON.fromJson(reader, MAP_TYPE);
                    if (loaded != null) {
                        for (Map.Entry<String, Long> entry : loaded.entrySet()) {
                            Identifier id = Identifier.tryParse(entry.getKey());
                            if (id != null && entry.getValue() != null) {
                                XP_MAP.put(id, Math.max(0L, entry.getValue()));
                            }
                        }
                    }
                }
            }
            Sushirpg.LOGGER.info("Loaded {} mob XP entries from {}", XP_MAP.size(), configFile.getFileName());
        } catch (Exception e) {
            Sushirpg.LOGGER.error("Failed to load mob XP configuration: {}", e.getMessage(), e);
        }
    }

    public static long getXpFor(EntityType<?> type) {
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        if (id != null && XP_MAP.containsKey(id)) {
            return XP_MAP.get(id);
        }
        // Fallback for living mobs not explicitly mapped in json
        if (type.getCategory() != MobCategory.MISC) {
            return DEFAULT_XP;
        }
        return 0L;
    }

    public static int getEntryCount() {
        return XP_MAP.size();
    }
}
