package com.sushifishpirate.sushirpg.mob;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Admin tool for recording walking paths for mobs (e.g. Goblin King walking out before a fight).
 * Use "Mob Walking Path Stick": left-click blocks to add waypoints, right-click to remove.
 */
public final class MobPathManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path SAVE_PATH = FabricLoader.getInstance().getConfigDir().resolve("sushirpg_mob_paths.json");
    private static final String BUNDLED_PATH = "/data/sushirpg/mob_paths.json";
    private static final String STICK_TAG = "sushirpg_mob_path_stick";

    public record PathPoint(double x, double y, double z) {}

    private static final Map<UUID, List<BlockPos>> SELECTIONS = new ConcurrentHashMap<>();
    private static final Map<String, List<PathPoint>> SAVED_PATHS = new LinkedHashMap<>();

    private MobPathManager() {}

    public static boolean isMobPathStick(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(Items.STICK)) return false;
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return false;
        return data.copyTag().getBooleanOr(STICK_TAG, false);
    }

    public static void giveStick(ServerPlayer player) {
        ItemStack stick = new ItemStack(Items.STICK);
        stick.set(DataComponents.CUSTOM_NAME, Component.literal("§6§lMob Walking Path Stick"));
        CompoundTag tag = new CompoundTag();
        tag.putBoolean(STICK_TAG, true);
        stick.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        player.getInventory().add(stick);
        player.sendSystemMessage(Component.literal(
                "§6[MobPath] §fGiven §eMob Walking Path Stick§f! Left-click = §aadd§f, Right-click = §cremove§f."
        ));
    }

    public static void register() {
        load();

        // Left-click block = add waypoint
        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (!isMobPathStick(player.getMainHandItem())) return InteractionResult.PASS;
            if (!world.isClientSide() && player instanceof ServerPlayer sp) {
                List<BlockPos> list = SELECTIONS.computeIfAbsent(sp.getUUID(), k -> new ArrayList<>());
                BlockPos p = pos.immutable();
                if (list.isEmpty() || !list.getLast().equals(p)) {
                    list.add(p);
                    sp.sendSystemMessage(Component.literal(
                            "§6[MobPath] §a+ Added §e#" + list.size() + " §7(" + p.getX() + ", " + p.getY() + ", " + p.getZ() + ")"
                    ));
                }
            }
            return InteractionResult.SUCCESS;
        });

        // Right-click block = remove matching or last waypoint
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (!isMobPathStick(player.getMainHandItem())) return InteractionResult.PASS;
            if (!world.isClientSide() && player instanceof ServerPlayer sp) {
                List<BlockPos> list = SELECTIONS.get(sp.getUUID());
                if (list == null || list.isEmpty()) {
                    sp.sendSystemMessage(Component.literal("§6[MobPath] §cSelection is empty."));
                } else {
                    BlockPos clicked = hitResult.getBlockPos().immutable();
                    if (list.remove(clicked)) {
                        sp.sendSystemMessage(Component.literal(
                                "§6[MobPath] §c- Removed §7(" + clicked.getX() + ", " + clicked.getY() + ", " + clicked.getZ() + ") §f(" + list.size() + " left)"
                        ));
                    } else {
                        BlockPos last = list.removeLast();
                        sp.sendSystemMessage(Component.literal(
                                "§6[MobPath] §c- Removed last §7(" + last.getX() + ", " + last.getY() + ", " + last.getZ() + ") §f(" + list.size() + " left)"
                        ));
                    }
                }
            }
            return InteractionResult.SUCCESS;
        });
    }

    public static int savePath(ServerPlayer player, String name) {
        List<BlockPos> sel = SELECTIONS.get(player.getUUID());
        if (sel == null || sel.isEmpty()) {
            player.sendSystemMessage(Component.literal("§6[MobPath] §cSelect at least 1 block first!"));
            return 0;
        }
        List<PathPoint> pts = new ArrayList<>();
        for (BlockPos p : sel) {
            pts.add(new PathPoint(p.getX() + 0.5, p.getY() + 1.0, p.getZ() + 0.5));
        }
        SAVED_PATHS.put(name.toLowerCase(Locale.ROOT), pts);
        sel.clear();
        save();
        player.sendSystemMessage(Component.literal(
                "§6[MobPath] §aSaved path §e" + name + " §7(" + pts.size() + " points). Selection reset to 0."
        ));
        return 1;
    }

    public static int listPaths(ServerPlayer player) {
        if (SAVED_PATHS.isEmpty()) {
            player.sendSystemMessage(Component.literal("§6[MobPath] §fNo mob paths saved yet."));
            return 1;
        }
        player.sendSystemMessage(Component.literal("§6[Mob Paths] §f(" + SAVED_PATHS.size() + ")"));
        for (var e : SAVED_PATHS.entrySet()) {
            player.sendSystemMessage(Component.literal(" §7- §e" + e.getKey() + " §7(" + e.getValue().size() + " points)"));
        }
        return 1;
    }

    public static int removePath(ServerPlayer player, String name) {
        if (SAVED_PATHS.remove(name.toLowerCase(Locale.ROOT)) == null) {
            player.sendSystemMessage(Component.literal("§6[MobPath] §cPath not found: §e" + name));
            return 0;
        }
        save();
        player.sendSystemMessage(Component.literal("§6[MobPath] §aRemoved path §e" + name));
        return 1;
    }

    public static List<PathPoint> getSavedPath(String name) {
        List<PathPoint> pts = SAVED_PATHS.get(name.toLowerCase(Locale.ROOT));
        return pts != null ? pts : Collections.emptyList();
    }

    public static Set<String> getPathNames() {
        return Collections.unmodifiableSet(SAVED_PATHS.keySet());
    }

    private static void save() {
        try {
            Files.createDirectories(SAVE_PATH.getParent());
            Files.writeString(SAVE_PATH, GSON.toJson(SAVED_PATHS), StandardCharsets.UTF_8);
        } catch (IOException ignored) {}
    }

    private static void load() {
        SAVED_PATHS.clear();
        try (var in = MobPathManager.class.getResourceAsStream(BUNDLED_PATH)) {
            if (in != null) {
                String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                Type type = new TypeToken<LinkedHashMap<String, List<PathPoint>>>() {}.getType();
                Map<String, List<PathPoint>> bundled = GSON.fromJson(json, type);
                if (bundled != null) SAVED_PATHS.putAll(bundled);
            }
        } catch (IOException ignored) {}
        if (!Files.exists(SAVE_PATH)) return;
        try {
            String json = Files.readString(SAVE_PATH, StandardCharsets.UTF_8);
            Type type = new TypeToken<LinkedHashMap<String, List<PathPoint>>>() {}.getType();
            Map<String, List<PathPoint>> loaded = GSON.fromJson(json, type);
            if (loaded != null) SAVED_PATHS.putAll(loaded);
        } catch (IOException ignored) {}
    }
}
