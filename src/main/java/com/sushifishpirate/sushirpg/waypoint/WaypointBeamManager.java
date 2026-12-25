package com.sushifishpirate.sushirpg.waypoint;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.sushifishpirate.sushirpg.entity.SushirpgEntities;
import com.sushifishpirate.sushirpg.entity.WaypointBeamEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Admin-only FULL Waypoint Beam system.
 * Spawns genuine translucent fullbright vertical beacon-style beam entities (WaypointBeamEntity).
 * Normal players can only see the beams; only admins can create/remove/list them.
 */
public final class WaypointBeamManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path SAVE_PATH = FabricLoader.getInstance().getConfigDir().resolve("sushirpg_waypoints.json");
    private static final String BUNDLED_PATH = "/data/sushirpg/waypoints.json";

    public static final class WaypointData {
        public String name;
        public double x;
        public double y;
        public double z;
        public int color = 0x55FF55;
        public String colorName = "green";
        public boolean globalVisible = true;
    }

    private static final Map<String, WaypointData> WAYPOINTS = new LinkedHashMap<>();
    private static final Map<String, UUID> SPAWNED_BEAMS = new ConcurrentHashMap<>();
    private static final Map<UUID, Set<String>> PLAYER_VISIBLE = new ConcurrentHashMap<>();

    public static final Map<String, Integer> COLOR_MAP = Map.ofEntries(
            Map.entry("green", 0x55FF55),
            Map.entry("red", 0xFF3333),
            Map.entry("blue", 0x3377FF),
            Map.entry("aqua", 0x55FFFF),
            Map.entry("cyan", 0x55FFFF),
            Map.entry("yellow", 0xFFFF55),
            Map.entry("gold", 0xFFAA00),
            Map.entry("orange", 0xFF8822),
            Map.entry("purple", 0xAA44FF),
            Map.entry("pink", 0xFF66CC),
            Map.entry("white", 0xFFFFFF)
    );

    private WaypointBeamManager() {}

    public static void register() {
        load();
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            ServerLevel level = server.overworld();
            // Clean up any stale beam entities and spawn fresh from saved data
            for (WaypointData wp : WAYPOINTS.values()) {
                if (wp.globalVisible) {
                    spawnBeamEntity(level, wp);
                }
            }
        });
    }

    private static void spawnBeamEntity(ServerLevel level, WaypointData wp) {
        String key = wp.name.toLowerCase(Locale.ROOT);
        removeBeamEntity(level, key);
        WaypointBeamEntity beam = SushirpgEntities.WAYPOINT_BEAM.create(level, EntitySpawnReason.COMMAND);
        if (beam != null) {
            beam.setPos(wp.x, wp.y, wp.z);
            beam.setBeamColor(wp.color);
            beam.setWaypointName(wp.name);
            level.addFreshEntity(beam);
            SPAWNED_BEAMS.put(key, beam.getUUID());
        }
    }

    private static void removeBeamEntity(ServerLevel level, String key) {
        UUID id = SPAWNED_BEAMS.remove(key);
        if (id != null) {
            Entity e = level.getEntity(id);
            if (e != null) e.discard();
        }
    }

    public static int createWaypoint(ServerPlayer admin, String name, double x, double y, double z, String colorInput) {
        int rgb = parseColor(colorInput);
        WaypointData wp = new WaypointData();
        wp.name = name;
        wp.x = x;
        wp.y = y;
        wp.z = z;
        wp.color = rgb;
        wp.colorName = colorInput.toLowerCase(Locale.ROOT);
        wp.globalVisible = true;
        WAYPOINTS.put(name.toLowerCase(Locale.ROOT), wp);
        spawnBeamEntity(admin.level(), wp);
        save();
        admin.sendSystemMessage(Component.literal(
                "§a[Waypoint] §fCreated full beam §e" + name + " §7(" + String.format("%.1f, %.1f, %.1f", x, y, z) + ") §fcolor: §b" + wp.colorName
        ));
        return 1;
    }

    public static int removeWaypoint(ServerPlayer admin, String name) {
        String key = name.toLowerCase(Locale.ROOT);
        WaypointData removed = WAYPOINTS.remove(key);
        if (removed == null) {
            admin.sendSystemMessage(Component.literal("§c[Waypoint] §fNot found: §e" + name));
            return 0;
        }
        removeBeamEntity(admin.level(), key);
        save();
        admin.sendSystemMessage(Component.literal("§a[Waypoint] §fRemoved §e" + name));
        return 1;
    }

    public static int listWaypoints(ServerPlayer admin) {
        if (WAYPOINTS.isEmpty()) {
            admin.sendSystemMessage(Component.literal("§e[Waypoint] §fNo waypoints created yet."));
            return 1;
        }
        admin.sendSystemMessage(Component.literal("§6[Waypoints] §f(" + WAYPOINTS.size() + ")"));
        for (WaypointData wp : WAYPOINTS.values()) {
            admin.sendSystemMessage(Component.literal(
                    " §7- §e" + wp.name + " §7(" + String.format("%.1f, %.1f, %.1f", wp.x, wp.y, wp.z) + ") §b[" + wp.colorName + "]"
                            + (wp.globalVisible ? " §a[GLOBAL]" : " §8[PER-PLAYER]")
            ));
        }
        return 1;
    }

    public static void showWaypoint(ServerLevel level, String name) {
        String key = name.toLowerCase(Locale.ROOT);
        WaypointData wp = WAYPOINTS.get(key);
        if (wp != null) {
            spawnBeamEntity(level, wp);
        }
    }

    public static void hideWaypoint(ServerLevel level, String name) {
        removeBeamEntity(level, name.toLowerCase(Locale.ROOT));
    }

    public static void showForPlayer(ServerPlayer player, String name) {
        PLAYER_VISIBLE.computeIfAbsent(player.getUUID(), k -> ConcurrentHashMap.newKeySet())
                .add(name.toLowerCase(Locale.ROOT));
    }

    public static void hideForPlayer(ServerPlayer player, String name) {
        Set<String> set = PLAYER_VISIBLE.get(player.getUUID());
        if (set != null) set.remove(name.toLowerCase(Locale.ROOT));
    }

    public static Set<String> getWaypointNames() {
        return Collections.unmodifiableSet(WAYPOINTS.keySet());
    }

    public static Set<String> getColorNames() {
        return COLOR_MAP.keySet();
    }

    private static int parseColor(String input) {
        String s = input.toLowerCase(Locale.ROOT).trim();
        if (COLOR_MAP.containsKey(s)) return COLOR_MAP.get(s);
        try {
            if (s.startsWith("#")) s = s.substring(1);
            if (s.startsWith("0x")) s = s.substring(2);
            return Integer.parseInt(s, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return 0x55FF55;
        }
    }

    private static void save() {
        try {
            Files.createDirectories(SAVE_PATH.getParent());
            Files.writeString(SAVE_PATH, GSON.toJson(WAYPOINTS), StandardCharsets.UTF_8);
        } catch (IOException ignored) {}
    }

    private static void load() {
        WAYPOINTS.clear();
        try (var in = WaypointBeamManager.class.getResourceAsStream(BUNDLED_PATH)) {
            if (in != null) {
                String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                Type type = new TypeToken<LinkedHashMap<String, WaypointData>>() {}.getType();
                Map<String, WaypointData> bundled = GSON.fromJson(json, type);
                if (bundled != null) WAYPOINTS.putAll(bundled);
            }
        } catch (IOException ignored) {}
        if (!Files.exists(SAVE_PATH)) return;
        try {
            String json = Files.readString(SAVE_PATH, StandardCharsets.UTF_8);
            Type type = new TypeToken<LinkedHashMap<String, WaypointData>>() {}.getType();
            Map<String, WaypointData> loaded = GSON.fromJson(json, type);
            if (loaded != null) WAYPOINTS.putAll(loaded);
        } catch (IOException ignored) {}
    }
}
