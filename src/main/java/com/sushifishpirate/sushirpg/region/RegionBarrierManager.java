package com.sushifishpirate.sushirpg.region;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.sushifishpirate.sushirpg.item.SushirpgItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * Standalone Region Barrier System.
 * Players who enter a named region without meeting its hardcoded requirement
 * are pushed back ~5 blocks away from the region center.
 *
 * Not linked to any quest or system by default — add hardcoded rules in REQUIREMENTS.
 */
public final class RegionBarrierManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path SAVE_PATH = FabricLoader.getInstance().getConfigDir().resolve("sushirpg_regions.json");
    private static final String BUNDLED_PATH = "/data/sushirpg/regions.json";

    public static final class RegionData {
        public String name;
        public int minX, minY, minZ;
        public int maxX, maxY, maxZ;
        public String message = "§cYou cannot enter this area yet.";

        public boolean contains(double x, double y, double z) {
            return x >= minX && x <= maxX + 1.0
                    && y >= minY && y <= maxY + 1.0
                    && z >= minZ && z <= maxZ + 1.0;
        }

        public double centerX() {
            return (minX + maxX + 1.0) * 0.5;
        }

        public double centerZ() {
            return (minZ + maxZ + 1.0) * 0.5;
        }
    }

    /**
     * Hardcoded requirements per region name (lowercase).
     * Return true if the player IS allowed to enter, false to push them back.
     *
     * Example:
     *   REQUIREMENTS.put("castle_gate", player -> player.entityTags().contains("QUEST_1_COMPLETED"));
     */
    public static final Map<String, Predicate<ServerPlayer>> REQUIREMENTS = new ConcurrentHashMap<>();

    private static final Map<UUID, BlockPos> POS1 = new ConcurrentHashMap<>();
    private static final Map<UUID, BlockPos> POS2 = new ConcurrentHashMap<>();
    private static final Map<String, RegionData> REGIONS = new LinkedHashMap<>();
    private static final Map<UUID, Long> MESSAGE_COOLDOWN = new ConcurrentHashMap<>();
    private static final Set<UUID> BYPASS_PLAYERS = ConcurrentHashMap.newKeySet();
    private static int tickCounter = 0;

    private RegionBarrierManager() {}

    public static void register() {
        load();

        // Left-click block = pos1
        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (!player.getMainHandItem().is(SushirpgItems.REGION_WAND)) return InteractionResult.PASS;
            if (!world.isClientSide() && player instanceof ServerPlayer sp) {
                BlockPos p = pos.immutable();
                if (!p.equals(POS1.get(sp.getUUID()))) {
                    POS1.put(sp.getUUID(), p);
                    sp.sendSystemMessage(Component.literal(
                            "§b[Region] §fPos1 set to §e(" + p.getX() + ", " + p.getY() + ", " + p.getZ() + ")"
                    ));
                }
            }
            return InteractionResult.SUCCESS;
        });

        // Right-click block = pos2
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (!player.getMainHandItem().is(SushirpgItems.REGION_WAND)) return InteractionResult.PASS;
            if (!world.isClientSide() && player instanceof ServerPlayer sp) {
                BlockPos p = hitResult.getBlockPos().immutable();
                if (!p.equals(POS2.get(sp.getUUID()))) {
                    POS2.put(sp.getUUID(), p);
                    sp.sendSystemMessage(Component.literal(
                            "§b[Region] §fPos2 set to §e(" + p.getX() + ", " + p.getY() + ", " + p.getZ() + ")"
                    ));
                }
            }
            return InteractionResult.SUCCESS;
        });

        // Enforce region pushback (applies to opped & creative players unless bypass is enabled)
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            if (tickCounter % 2 != 0 || REGIONS.isEmpty()) return;

            long now = System.currentTimeMillis();
            for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
                if (BYPASS_PLAYERS.contains(sp.getUUID())) continue;

                double px = sp.getX();
                double py = sp.getY();
                double pz = sp.getZ();

                for (RegionData r : REGIONS.values()) {
                    if (!r.contains(px, py, pz)) continue;

                    Predicate<ServerPlayer> req = REQUIREMENTS.get(r.name.toLowerCase(Locale.ROOT));
                    if (req != null && req.test(sp)) continue;

                    // Compute push direction away from region center
                    double dx = px - r.centerX();
                    double dz = pz - r.centerZ();
                    double len = Math.sqrt(dx * dx + dz * dz);
                    if (len < 0.001) {
                        var look = sp.getLookAngle();
                        dx = -look.x;
                        dz = -look.z;
                        len = Math.max(0.001, Math.sqrt(dx * dx + dz * dz));
                    }
                    double nx = dx / len;
                    double nz = dz / len;

                    // Force push backwards ~5 blocks (works in creative/op too)
                    sp.setDeltaMovement(nx * 1.45, 0.35, nz * 1.45);
                    sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(sp));

                    long last = MESSAGE_COOLDOWN.getOrDefault(sp.getUUID(), 0L);
                    if (now - last >= 1200L) {
                        MESSAGE_COOLDOWN.put(sp.getUUID(), now);
                        sp.sendSystemMessage(Component.literal(r.message));
                        sp.playSound(SoundEvents.NOTE_BLOCK_BASS.value(), 0.9F, 0.7F);
                    }
                    break;
                }
            }
        });
    }

    public static int giveWand(ServerPlayer player) {
        var stack = new net.minecraft.world.item.ItemStack(SushirpgItems.REGION_WAND);
        if (!player.getInventory().add(stack)) {
            player.spawnAtLocation(player.level(), stack);
        }
        player.sendSystemMessage(Component.literal("§b[Region] §fGiven §eRegion Barrier Wand§f. Left-click = Pos1, Right-click = Pos2."));
        return 1;
    }

    public static int toggleBypass(ServerPlayer player) {
        UUID id = player.getUUID();
        if (BYPASS_PLAYERS.remove(id)) {
            player.sendSystemMessage(Component.literal("§c[Region] §fRegion bypass §cDISABLED§f."));
        } else {
            BYPASS_PLAYERS.add(id);
            player.sendSystemMessage(Component.literal("§a[Region] §fRegion bypass §aENABLED§f."));
        }
        return 1;
    }

    public static int createRegion(ServerPlayer player, String name) {
        BlockPos p1 = POS1.get(player.getUUID());
        BlockPos p2 = POS2.get(player.getUUID());
        if (p1 == null || p2 == null) {
            player.sendSystemMessage(Component.literal("§c[Region] §fSet both Pos1 (left-click) and Pos2 (right-click) with the Region Barrier Wand first."));
            return 0;
        }
        RegionData data = new RegionData();
        data.name = name;
        data.minX = Math.min(p1.getX(), p2.getX());
        data.minY = Math.min(p1.getY(), p2.getY());
        data.minZ = Math.min(p1.getZ(), p2.getZ());
        data.maxX = Math.max(p1.getX(), p2.getX());
        data.maxY = Math.max(p1.getY(), p2.getY());
        data.maxZ = Math.max(p1.getZ(), p2.getZ());

        REGIONS.put(name.toLowerCase(Locale.ROOT), data);
        POS1.remove(player.getUUID());
        POS2.remove(player.getUUID());
        save();

        player.sendSystemMessage(Component.literal(
                "§a[Region] §fCreated region §e" + name + " §7(" +
                        data.minX + "," + data.minY + "," + data.minZ + " → " +
                        data.maxX + "," + data.maxY + "," + data.maxZ + ")"
        ));
        return 1;
    }

    public static int removeRegion(ServerPlayer player, String name) {
        RegionData removed = REGIONS.remove(name.toLowerCase(Locale.ROOT));
        if (removed == null) {
            player.sendSystemMessage(Component.literal("§c[Region] §fRegion not found: §e" + name));
            return 0;
        }
        save();
        player.sendSystemMessage(Component.literal("§a[Region] §fRemoved region §e" + name));
        return 1;
    }

    public static int setMessage(ServerPlayer player, String name, String message) {
        RegionData data = REGIONS.get(name.toLowerCase(Locale.ROOT));
        if (data == null) {
            player.sendSystemMessage(Component.literal("§c[Region] §fRegion not found: §e" + name));
            return 0;
        }
        data.message = message.replace('&', '§');
        save();
        player.sendSystemMessage(Component.literal("§a[Region] §fUpdated message for §e" + name + "§f: " + data.message));
        return 1;
    }

    public static int listRegions(ServerPlayer player) {
        if (REGIONS.isEmpty()) {
            player.sendSystemMessage(Component.literal("§e[Region] §fNo regions created yet."));
            return 1;
        }
        player.sendSystemMessage(Component.literal("§6[Regions] §f(" + REGIONS.size() + ")"));
        for (RegionData r : REGIONS.values()) {
            boolean hasReq = REQUIREMENTS.containsKey(r.name.toLowerCase(Locale.ROOT));
            player.sendSystemMessage(Component.literal(
                    " §7- §e" + r.name + " §7(" + r.minX + "," + r.minY + "," + r.minZ + " → " +
                            r.maxX + "," + r.maxY + "," + r.maxZ + ") " + (hasReq ? "§a[REQ]" : "§8[OPEN]")
            ));
        }
        return 1;
    }

    public static Set<String> getRegionNames() {
        return Collections.unmodifiableSet(REGIONS.keySet());
    }

    private static void save() {
        try {
            Files.createDirectories(SAVE_PATH.getParent());
            Files.writeString(SAVE_PATH, GSON.toJson(REGIONS), StandardCharsets.UTF_8);
        } catch (IOException ignored) {}
    }

    private static void load() {
        REGIONS.clear();
        try (var in = RegionBarrierManager.class.getResourceAsStream(BUNDLED_PATH)) {
            if (in != null) {
                String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                Type type = new TypeToken<LinkedHashMap<String, RegionData>>() {}.getType();
                Map<String, RegionData> bundled = GSON.fromJson(json, type);
                if (bundled != null) REGIONS.putAll(bundled);
            }
        } catch (IOException ignored) {}
        if (!Files.exists(SAVE_PATH)) return;
        try {
            String json = Files.readString(SAVE_PATH, StandardCharsets.UTF_8);
            Type type = new TypeToken<LinkedHashMap<String, RegionData>>() {}.getType();
            Map<String, RegionData> loaded = GSON.fromJson(json, type);
            if (loaded != null) REGIONS.putAll(loaded);
        } catch (IOException ignored) {}
    }
}
