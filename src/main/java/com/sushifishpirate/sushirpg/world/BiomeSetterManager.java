package com.sushifishpirate.sushirpg.world;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WorldEdit-style Biome Setter tool.
 * Uses a custom Biome Wand (left-click = Pos1, right-click = Pos2) to change
 * the biome (grass/foliage color + F3 biome name) live without touching any blocks.
 */
public final class BiomeSetterManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path SAVE_PATH = FabricLoader.getInstance().getConfigDir().resolve("sushirpg_biomes.json");
    private static final String BUNDLED_PATH = "/data/sushirpg/biomes.json";
    private static final String WAND_TAG = "sushirpg_biome_wand";

    public static final class BiomeAreaData {
        public String name;
        public String biome; // e.g. "minecraft:pale_garden"
        public int minX, minY, minZ;
        public int maxX, maxY, maxZ;
    }

    private static final Map<UUID, BlockPos> POS1 = new ConcurrentHashMap<>();
    private static final Map<UUID, BlockPos> POS2 = new ConcurrentHashMap<>();
    private static final Map<String, BiomeAreaData> AREAS = new LinkedHashMap<>();

    private BiomeSetterManager() {}

    public static boolean isBiomeWand(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(Items.BLAZE_ROD)) return false;
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return false;
        return data.copyTag().getBooleanOr(WAND_TAG, false);
    }

    public static void giveWand(ServerPlayer player) {
        ItemStack wand = new ItemStack(Items.BLAZE_ROD);
        wand.set(DataComponents.CUSTOM_NAME, Component.literal("§a§lBiome Wand"));
        CompoundTag tag = new CompoundTag();
        tag.putBoolean(WAND_TAG, true);
        wand.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        player.getInventory().add(wand);
        player.sendSystemMessage(Component.literal(
                "§a[Biome] §fGiven §eBiome Wand§f! Left-click = §bPos1§f, Right-click = §bPos2§f."
        ));
    }

    public static void register() {
        load();

        // Left-click block = Pos1
        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (!isBiomeWand(player.getMainHandItem())) return InteractionResult.PASS;
            if (!world.isClientSide() && player instanceof ServerPlayer sp) {
                BlockPos p = pos.immutable();
                if (!p.equals(POS1.get(sp.getUUID()))) {
                    POS1.put(sp.getUUID(), p);
                    sp.sendSystemMessage(Component.literal(
                            "§a[Biome] §fPos1 set to §e(" + p.getX() + ", " + p.getY() + ", " + p.getZ() + ")"
                    ));
                }
            }
            return InteractionResult.SUCCESS;
        });

        // Right-click block = Pos2
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (!isBiomeWand(player.getMainHandItem())) return InteractionResult.PASS;
            if (!world.isClientSide() && player instanceof ServerPlayer sp) {
                BlockPos p = hitResult.getBlockPos().immutable();
                if (!p.equals(POS2.get(sp.getUUID()))) {
                    POS2.put(sp.getUUID(), p);
                    sp.sendSystemMessage(Component.literal(
                            "§a[Biome] §fPos2 set to §e(" + p.getX() + ", " + p.getY() + ", " + p.getZ() + ")"
                    ));
                }
            }
            return InteractionResult.SUCCESS;
        });

        // Auto-apply saved biome areas on server start
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            if (AREAS.isEmpty()) return;
            ServerLevel level = server.overworld();
            for (BiomeAreaData area : AREAS.values()) {
                applyArea(level, area);
            }
        });
    }

    public static int setBiome(ServerPlayer player, String areaName, String biomeInput) {
        BlockPos p1 = POS1.get(player.getUUID());
        BlockPos p2 = POS2.get(player.getUUID());
        if (p1 == null || p2 == null) {
            player.sendSystemMessage(Component.literal("§c[Biome] §fSelect both §ePos1 §f(left-click) and §ePos2 §f(right-click) first!"));
            return 0;
        }

        String idStr = biomeInput.contains(":") ? biomeInput : "minecraft:" + biomeInput;
        Identifier biomeId = Identifier.tryParse(idStr);
        if (biomeId == null) {
            player.sendSystemMessage(Component.literal("§c[Biome] §fInvalid biome name: §e" + biomeInput));
            return 0;
        }

        ServerLevel level = player.level();
        var biomeRegistry = level.registryAccess().lookupOrThrow(Registries.BIOME);
        ResourceKey<Biome> key = ResourceKey.create(Registries.BIOME, biomeId);
        Optional<Holder.Reference<Biome>> holderOpt = biomeRegistry.get(key);
        if (holderOpt.isEmpty()) {
            player.sendSystemMessage(Component.literal("§c[Biome] §fUnknown biome: §e" + idStr));
            return 0;
        }

        BiomeAreaData area = new BiomeAreaData();
        area.name = areaName;
        area.biome = idStr;
        area.minX = Math.min(p1.getX(), p2.getX());
        area.minY = Math.min(p1.getY(), p2.getY());
        area.minZ = Math.min(p1.getZ(), p2.getZ());
        area.maxX = Math.max(p1.getX(), p2.getX());
        area.maxY = Math.max(p1.getY(), p2.getY());
        area.maxZ = Math.max(p1.getZ(), p2.getZ());

        AREAS.put(areaName.toLowerCase(Locale.ROOT), area);
        int chunksUpdated = applyArea(level, area);
        save();

        player.sendSystemMessage(Component.literal(
                "§a[Biome] §fSet §e" + areaName + " §fto §b" + idStr + " §7(" + chunksUpdated + " chunks updated)"
        ));
        return 1;
    }

    public static int listAreas(ServerPlayer player) {
        if (AREAS.isEmpty()) {
            player.sendSystemMessage(Component.literal("§e[Biome] §fNo biome areas saved yet."));
            return 1;
        }
        player.sendSystemMessage(Component.literal("§6[Biome Areas] §f(" + AREAS.size() + ")"));
        for (BiomeAreaData a : AREAS.values()) {
            player.sendSystemMessage(Component.literal(
                    " §7- §e" + a.name + " §b[" + a.biome + "] §7(" + a.minX + "," + a.minY + "," + a.minZ + " → " + a.maxX + "," + a.maxY + "," + a.maxZ + ")"
            ));
        }
        return 1;
    }

    public static int removeArea(ServerPlayer player, String areaName) {
        BiomeAreaData removed = AREAS.remove(areaName.toLowerCase(Locale.ROOT));
        if (removed == null) {
            player.sendSystemMessage(Component.literal("§c[Biome] §fArea not found: §e" + areaName));
            return 0;
        }
        save();
        player.sendSystemMessage(Component.literal("§a[Biome] §fRemoved biome area §e" + areaName));
        return 1;
    }

    public static Set<String> getAreaNames() {
        return Collections.unmodifiableSet(AREAS.keySet());
    }

    public static String getAreaNameAt(int x, int y, int z) {
        for (BiomeAreaData a : AREAS.values()) {
            if (x >= a.minX && x <= a.maxX
                    && y >= a.minY && y <= a.maxY
                    && z >= a.minZ && z <= a.maxZ) {
                return a.name;
            }
        }
        return null;
    }

    private static int applyArea(ServerLevel level, BiomeAreaData area) {
        Identifier biomeId = Identifier.tryParse(area.biome);
        if (biomeId == null) return 0;
        var biomeRegistry = level.registryAccess().lookupOrThrow(Registries.BIOME);
        ResourceKey<Biome> key = ResourceKey.create(Registries.BIOME, biomeId);
        Optional<Holder.Reference<Biome>> holderOpt = biomeRegistry.get(key);
        if (holderOpt.isEmpty()) return 0;
        Holder<Biome> biomeHolder = holderOpt.get();

        int minChunkX = area.minX >> 4;
        int maxChunkX = area.maxX >> 4;
        int minChunkZ = area.minZ >> 4;
        int maxChunkZ = area.maxZ >> 4;

        List<ChunkAccess> modified = new ArrayList<>();
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                ChunkAccess chunk = level.getChunk(cx, cz);
                LevelChunkSection[] sections = chunk.getSections();
                boolean changed = false;
                for (int si = 0; si < sections.length; si++) {
                    int secMinY = chunk.getMinY() + (si << 4);
                    int secMaxY = secMinY + 15;
                    if (secMaxY < area.minY || secMinY > area.maxY) continue;
                    LevelChunkSection section = sections[si];
                    if (section.getBiomes() instanceof PalettedContainer<Holder<Biome>> container) {
                        for (int qy = 0; qy < 4; qy++) {
                            int wy = secMinY + (qy << 2);
                            if (wy + 3 < area.minY || wy > area.maxY) continue;
                            for (int qx = 0; qx < 4; qx++) {
                                int wx = (cx << 4) + (qx << 2);
                                if (wx + 3 < area.minX || wx > area.maxX) continue;
                                for (int qz = 0; qz < 4; qz++) {
                                    int wz = (cz << 4) + (qz << 2);
                                    if (wz + 3 < area.minZ || wz > area.maxZ) continue;
                                    container.getAndSetUnchecked(qx, qy, qz, biomeHolder);
                                    changed = true;
                                }
                            }
                        }
                    }
                }
                if (changed) {
                    chunk.markUnsaved();
                    modified.add(chunk);
                }
            }
        }
        if (!modified.isEmpty()) {
            level.getChunkSource().chunkMap.resendBiomesForChunks(modified);
        }
        return modified.size();
    }

    private static void save() {
        try {
            Files.createDirectories(SAVE_PATH.getParent());
            Files.writeString(SAVE_PATH, GSON.toJson(AREAS), StandardCharsets.UTF_8);
        } catch (IOException ignored) {}
    }

    private static void load() {
        AREAS.clear();
        try (var in = BiomeSetterManager.class.getResourceAsStream(BUNDLED_PATH)) {
            if (in != null) {
                String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                Type type = new TypeToken<LinkedHashMap<String, BiomeAreaData>>() {}.getType();
                Map<String, BiomeAreaData> bundled = GSON.fromJson(json, type);
                if (bundled != null) AREAS.putAll(bundled);
            }
        } catch (IOException ignored) {}
        if (!Files.exists(SAVE_PATH)) return;
        try {
            String json = Files.readString(SAVE_PATH, StandardCharsets.UTF_8);
            Type type = new TypeToken<LinkedHashMap<String, BiomeAreaData>>() {}.getType();
            Map<String, BiomeAreaData> loaded = GSON.fromJson(json, type);
            if (loaded != null) AREAS.putAll(loaded);
        } catch (IOException ignored) {}
    }
}
