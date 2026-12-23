package com.sushifishpirate.sushirpg.npc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.item.SushirpgItems;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;

/**
 * Records per-player block paths with the NPC WALKING PATH MAKER STICK,
 * saves named paths to config + mod resources, and loads built-in paths for all players.
 */
public final class NpcPathManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<UUID, List<BlockPos>> RECORDING = new ConcurrentHashMap<>();
    private static final Map<UUID, Map<BlockPos, UUID>> GLOW_MARKERS = new ConcurrentHashMap<>();
    private static int tickCounter = 0;
    private static final Map<String, List<BlockPos>> SAVED_PATHS = new ConcurrentHashMap<>();

    private static final Path PROJECT_RESOURCE_DIR =
            Path.of("C:\\Users\\emmai\\IdeaProjects\\SushiRPG\\src\\main\\resources\\data\\sushirpg\\npc_paths");

    private NpcPathManager() {
    }

    public static void register() {
        loadBundledPaths();
        loadConfigPaths();

        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            if (!player.getItemInHand(hand).is(SushirpgItems.NPC_WALKING_PATH_MAKER_STICK)) {
                return InteractionResult.PASS;
            }
            if (!world.isClientSide()) {
                List<BlockPos> path = RECORDING.computeIfAbsent(player.getUUID(), k -> new ArrayList<>());
                BlockPos immutable = pos.immutable();
                if (path.isEmpty() || !path.get(path.size() - 1).equals(immutable)) {
                    path.add(immutable);
                    player.sendSystemMessage(Component.literal(
                        "§a[NPC Path] Added block #" + path.size() + ": (" +
                        immutable.getX() + ", " + immutable.getY() + ", " + immutable.getZ() + ")"
                    ));
                }
            }
            return InteractionResult.SUCCESS;
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!player.getItemInHand(hand).is(SushirpgItems.NPC_WALKING_PATH_MAKER_STICK)) {
                return InteractionResult.PASS;
            }
            if (player.isShiftKeyDown()) return InteractionResult.PASS;
            if (!world.isClientSide() && world instanceof net.minecraft.server.level.ServerLevel sl) {
                List<BlockPos> path = RECORDING.get(player.getUUID());
                if (path != null) {
                    BlockPos pos = hitResult.getBlockPos().immutable();
                    if (path.remove(pos)) {
                        removeGlowMarker(sl, player.getUUID(), pos);
                        player.sendSystemMessage(Component.literal(
                            "§c[NPC Path] Unselected block (" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ") §7[" + path.size() + " left]"
                        ));
                    }
                }
            }
            return InteractionResult.SUCCESS;
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (player.isShiftKeyDown() && player.getItemInHand(hand).is(SushirpgItems.NPC_WALKING_PATH_MAKER_STICK)) {
                if (!world.isClientSide() && world instanceof net.minecraft.server.level.ServerLevel sl) {
                    RECORDING.remove(player.getUUID());
                    clearGlowMarkers(sl, player.getUUID());
                    player.sendSystemMessage(Component.literal("§e[NPC Path] Cleared recording (0 blocks)."));
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            if (tickCounter % 5 != 0) return;
            for (var sp : server.getPlayerList().getPlayers()) {
                boolean holding = sp.getMainHandItem().is(SushirpgItems.NPC_WALKING_PATH_MAKER_STICK)
                    || sp.getOffhandItem().is(SushirpgItems.NPC_WALKING_PATH_MAKER_STICK);
                var sl = sp.level();
                if (!holding) {
                    clearGlowMarkers(sl, sp.getUUID());
                } else {
                    List<BlockPos> path = RECORDING.get(sp.getUUID());
                    if (path != null && !path.isEmpty()) {
                        Map<BlockPos, UUID> markers = GLOW_MARKERS.computeIfAbsent(sp.getUUID(), k -> new ConcurrentHashMap<>());
                        for (BlockPos bp : path) {
                            if (!markers.containsKey(bp)) {
                                spawnGlowMarker(sl, sp.getUUID(), bp);
                            }
                        }
                    }
                }
            }
        });
    }

    private static void spawnGlowMarker(net.minecraft.server.level.ServerLevel level, UUID playerId, BlockPos pos) {
        var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(
            net.minecraft.resources.Identifier.withDefaultNamespace("block_display")
        );
        var entity = type.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        if (entity instanceof net.minecraft.world.entity.Display.BlockDisplay display) {
            display.setPos(pos.getX(), pos.getY(), pos.getZ());
            display.setBlockState(level.getBlockState(pos));
            display.setGlowingTag(true);
            display.setGlowColorOverride(0x55FF55);
            level.addFreshEntity(display);
            GLOW_MARKERS.computeIfAbsent(playerId, k -> new ConcurrentHashMap<>()).put(pos, display.getUUID());
        }
    }

    private static void removeGlowMarker(net.minecraft.server.level.ServerLevel level, UUID playerId, BlockPos pos) {
        Map<BlockPos, UUID> markers = GLOW_MARKERS.get(playerId);
        if (markers != null) {
            UUID id = markers.remove(pos);
            if (id != null) {
                var e = level.getEntity(id);
                if (e != null) e.discard();
            }
        }
    }

    private static void clearGlowMarkers(net.minecraft.server.level.ServerLevel level, UUID playerId) {
        Map<BlockPos, UUID> markers = GLOW_MARKERS.remove(playerId);
        if (markers != null) {
            for (UUID id : markers.values()) {
                var e = level.getEntity(id);
                if (e != null) e.discard();
            }
        }
    }

    public static List<BlockPos> getRecordedPath(UUID playerId) {
        List<BlockPos> list = RECORDING.get(playerId);
        return list == null ? Collections.emptyList() : new ArrayList<>(list);
    }

    public static void clearRecordedPath(UUID playerId) {
        RECORDING.remove(playerId);
    }

    public static boolean savePath(String rawName, List<BlockPos> blocks) {
        if (blocks == null || blocks.isEmpty()) {
            return false;
        }
        String name = rawName.toLowerCase();
        List<BlockPos> copy = new ArrayList<>(blocks);
        SAVED_PATHS.put(name, copy);

        JsonArray arr = new JsonArray();
        for (BlockPos p : copy) {
            JsonArray pt = new JsonArray();
            pt.add(p.getX());
            pt.add(p.getY());
            pt.add(p.getZ());
            arr.add(pt);
        }
        JsonObject root = new JsonObject();
        root.addProperty("name", name);
        root.add("blocks", arr);
        String json = GSON.toJson(root);

        try {
            Path configDir = FabricLoader.getInstance().getConfigDir().resolve("sushirpg").resolve("npc_paths");
            Files.createDirectories(configDir);
            Files.writeString(configDir.resolve(name + ".json"), json, StandardCharsets.UTF_8);
        } catch (Exception e) {
            Sushirpg.LOGGER.error("Failed to save NPC path {} to config", name, e);
        }

        if (Files.exists(PROJECT_RESOURCE_DIR.getParent())) {
            try {
                Files.createDirectories(PROJECT_RESOURCE_DIR);
                Files.writeString(PROJECT_RESOURCE_DIR.resolve(name + ".json"), json, StandardCharsets.UTF_8);
                writeIndexFile();
            } catch (Exception e) {
                Sushirpg.LOGGER.error("Failed to save NPC path {} to project resources", name, e);
            }
        }
        return true;
    }

    public static List<BlockPos> getSavedPath(String name) {
        List<BlockPos> list = SAVED_PATHS.get(name.toLowerCase());
        return list == null ? Collections.emptyList() : new ArrayList<>(list);
    }

    public static Set<String> getSavedPathNames() {
        return new TreeMap<>(SAVED_PATHS).keySet();
    }

    private static void writeIndexFile() throws Exception {
        JsonArray names = new JsonArray();
        for (String n : getSavedPathNames()) {
            names.add(n);
        }
        Files.writeString(PROJECT_RESOURCE_DIR.resolve("index.json"), GSON.toJson(names), StandardCharsets.UTF_8);
    }

    private static void loadBundledPaths() {
        try (InputStream in = NpcPathManager.class.getResourceAsStream("/data/sushirpg/npc_paths/index.json")) {
            if (in == null) return;
            JsonArray names = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonArray();
            for (JsonElement el : names) {
                String name = el.getAsString();
                try (InputStream pin = NpcPathManager.class.getResourceAsStream("/data/sushirpg/npc_paths/" + name + ".json")) {
                    if (pin != null) {
                        parseAndPut(pin);
                    }
                }
            }
        } catch (Exception e) {
            Sushirpg.LOGGER.error("Failed to load bundled NPC paths", e);
        }
    }

    private static void loadConfigPaths() {
        try {
            Path configDir = FabricLoader.getInstance().getConfigDir().resolve("sushirpg").resolve("npc_paths");
            if (!Files.exists(configDir)) return;
            try (var stream = Files.list(configDir)) {
                stream.filter(p -> p.toString().endsWith(".json")).forEach(p -> {
                    try (InputStream in = Files.newInputStream(p)) {
                        parseAndPut(in);
                    } catch (Exception ignored) {}
                });
            }
        } catch (Exception e) {
            Sushirpg.LOGGER.error("Failed to load config NPC paths", e);
        }
    }

    private static void parseAndPut(InputStream in) {
        JsonObject obj = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        String name = obj.get("name").getAsString().toLowerCase();
        List<BlockPos> blocks = new ArrayList<>();
        for (JsonElement el : obj.getAsJsonArray("blocks")) {
            JsonArray pt = el.getAsJsonArray();
            blocks.add(new BlockPos(pt.get(0).getAsInt(), pt.get(1).getAsInt(), pt.get(2).getAsInt()));
        }
        if (!blocks.isEmpty()) {
            SAVED_PATHS.put(name, blocks);
        }
    }
}
