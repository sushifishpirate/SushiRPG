package com.sushifishpirate.sushirpg.waypoint;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Admin-only Waypoint Beam system.
 * Normal players only see the colored vertical beams; only admins can create/remove/manage them.
 * Supports infinite named waypoints, custom colors, and both global or per-player visibility.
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
    private static final Map<UUID, Set<String>> PLAYER_VISIBLE = new ConcurrentHashMap<>();
    private static int tickCounter = 0;

    private WaypointBeamManager() {}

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

    public static void register() {
        load();

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            if (tickCounter % 4 != 0 || WAYPOINTS.isEmpty()) return;

            for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
                ServerLevel sl = sp.level();
                Set<String> customSet = PLAYER_VISIBLE.get(sp.getUUID());
                for (WaypointData wp : WAYPOINTS.values()) {
                    String key = wp.name.toLowerCase(Locale.ROOT);
                    boolean shouldSee = wp.globalVisible || (customSet != null && customSet.contains(key));
                    if (!shouldSee) continue;

                    DustParticleOptions dust = new DustParticleOptions(wp.color, 2.2F);
                    // Vertical beam rising 96 blocks from the waypoint position
                    for (int dy = 0; dy <= 96; dy += 2) {
                        sl.sendParticles(sp, dust, true, true, wp.x, wp.y + dy, wp.z, 1, 0.03, 0.25, 0.03, 0.0);
                    }
                }
            }
        });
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
        save();
        admin.sendSystemMessage(Component.literal(
                "§a[Waypoint] §fCreated §e" + name + " §7(" + String.format("%.1f, %.1f, %.1f", x, y, z) + ") §fcolor: §b" + wp.colorName
        ));
        return 1;
    }

    public static int removeWaypoint(ServerPlayer admin, String name) {
        WaypointData removed = WAYPOINTS.remove(name.toLowerCase(Locale.ROOT));
        if (removed == null) {
            admin.sendSystemMessage(Component.literal("§c[Waypoint] §fNot found: §e" + name));
            return 0;
        }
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
