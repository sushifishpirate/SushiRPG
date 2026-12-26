package com.sushifishpirate.sushirpg.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.entity.AdamNpcEntity;
import com.sushifishpirate.sushirpg.entity.SebastianNpcEntity;
import com.sushifishpirate.sushirpg.entity.SushirpgEntities;
import com.sushifishpirate.sushirpg.network.ClassNetworking;
import com.sushifishpirate.sushirpg.rpgclass.PlayerClassData;
import com.sushifishpirate.sushirpg.rpgclass.RpgClass;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Centralized, versioned, JSON-backed persistent data system for SushiRPG.
 * Saves all player progression (selected class, intro state, quest/dialogue tags)
 * and exact NPC locations into config/sushirpg_data/ so data survives crashes,
 * restarts, and mod updates.
 */
public final class SushiDataManager {

    private static final int DATA_VERSION = 2;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static volatile Path worldDataDir = null;

    private static Path dataDir() {
        return worldDataDir != null
                ? worldDataDir
                : FabricLoader.getInstance().getConfigDir().resolve("sushirpg_data_fallback");
    }

    private static Path playersDir() {
        return dataDir().resolve("players");
    }

    private static Path npcsFile() {
        return dataDir().resolve("npcs.json");
    }

    public static final class PlayerSaveData {
        public int dataVersion = DATA_VERSION;
        public String uuid;
        public String name;
        public String selectedClass = "";
        public boolean introCompleted = false;
        public String activeDialogue = "";
        public Set<String> tags = new LinkedHashSet<>();
        public String lastSavedAt = "";
    }

    public static final class NpcSaveData {
        public String type; // "adam" or "sebastian"
        public double x, y, z;
        public float yaw, pitch;
        public boolean questStarted = false;
        public String lastSavedAt = "";
    }

    private static final Map<UUID, PlayerSaveData> PLAYER_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, NpcSaveData> NPC_CACHE = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> PENDING_DIALOGUE_DELAY = new ConcurrentHashMap<>();
    private static int autoSaveTicks = 0;

    private SushiDataManager() {}

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            PLAYER_CACHE.clear();
            NPC_CACHE.clear();
            worldDataDir = server.getWorldPath(LevelResource.ROOT).resolve("sushirpg_data");
            ensureDirs();
            loadNpcs();
            restoreNpcs(server.overworld());
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            if (worldDataDir != null) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    savePlayer(player);
                }
                snapshotAndSaveNpcs(server.overworld());
            }
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            PLAYER_CACHE.clear();
            NPC_CACHE.clear();
            worldDataDir = null;
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (worldDataDir == null) {
                worldDataDir = server.getWorldPath(LevelResource.ROOT).resolve("sushirpg_data");
                ensureDirs();
            }
            ServerPlayer player = handler.getPlayer();
            loadAndApplyPlayer(player);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            if (worldDataDir != null) {
                savePlayer(handler.getPlayer());
                snapshotAndSaveNpcs(server.overworld());
            }
        });

        // Periodic auto-save every 40 ticks (2 seconds) so crashes never lose NPC positions or player state
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (worldDataDir == null) return;
            // Re-open any interrupted dialogue from line 1 after a short delay on rejoin
            if (!PENDING_DIALOGUE_DELAY.isEmpty()) {
                var dit = PENDING_DIALOGUE_DELAY.entrySet().iterator();
                while (dit.hasNext()) {
                    var entry = dit.next();
                    int left = entry.getValue() - 1;
                    if (left > 0) {
                        entry.setValue(left);
                        continue;
                    }
                    dit.remove();
                    ServerPlayer sp = server.getPlayerList().getPlayer(entry.getKey());
                    if (sp == null) continue;
                    PlayerSaveData d = PLAYER_CACHE.get(entry.getKey());
                    if (d == null || d.activeDialogue == null || d.activeDialogue.isEmpty()) continue;
                    switch (d.activeDialogue) {
                        case "adam_quest1" -> net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(
                                sp, new com.sushifishpirate.sushirpg.network.OpenAdamDialoguePayload());
                        case "adam_quest2_stage1" -> net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(
                                sp, new com.sushifishpirate.sushirpg.network.OpenAdamQuest2Stage1Payload());
                        case "sebastian_quest1" -> net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(
                                sp, new com.sushifishpirate.sushirpg.network.OpenSebastianDialoguePayload());
                    }
                }
            }
            autoSaveTicks++;
            if (autoSaveTicks % 40 == 0) {
                snapshotAndSaveNpcs(server.overworld());
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    savePlayer(player);
                }
            }
        });
    }

    private static void ensureDirs() {
        try {
            Files.createDirectories(playersDir());
        } catch (IOException ignored) {}
    }

    // ── Player Data ──────────────────────────────────────────────────────────

    public static void loadAndApplyPlayer(ServerPlayer player) {
        UUID uuid = player.getUUID();
        Path file = playersDir().resolve(uuid + ".json");
        PlayerSaveData data = null;
        if (Files.exists(file)) {
            try {
                String json = Files.readString(file, StandardCharsets.UTF_8);
                data = GSON.fromJson(json, PlayerSaveData.class);
            } catch (IOException e) {
                Sushirpg.LOGGER.warn("[SushiData] Failed to read player save for {}", uuid, e);
            }
        }
        if (data == null) {
            data = new PlayerSaveData();
            data.uuid = uuid.toString();
            data.name = player.getGameProfile().name();
        }
        PLAYER_CACHE.put(uuid, data);

        // Restore selected class if PlayerClassData doesn't have it (fixes rejoin asking for class again!)
        if (data.selectedClass != null && !data.selectedClass.isEmpty() && !PlayerClassData.hasClass(player)) {
            try {
                RpgClass cls = RpgClass.valueOf(data.selectedClass.toUpperCase(Locale.ROOT));
                PlayerClassData.setPlayerClass(player, cls);
                ClassNetworking.syncClassToClient(player, cls.name());
            } catch (IllegalArgumentException ignored) {}
        }

        // Restore all saved tags
        if (data.tags != null) {
            for (String tag : data.tags) {
                player.addTag(tag);
            }
        }

        // If player crashed/quit mid-dialogue, replay it from line 1 after 1 second
        if (data.activeDialogue != null && !data.activeDialogue.isEmpty()) {
            PENDING_DIALOGUE_DELAY.put(uuid, 20);
        }
    }

    public static void setActiveDialogue(ServerPlayer player, String dialogueId) {
        UUID uuid = player.getUUID();
        PlayerSaveData data = PLAYER_CACHE.computeIfAbsent(uuid, id -> {
            PlayerSaveData d = new PlayerSaveData();
            d.uuid = id.toString();
            return d;
        });
        data.activeDialogue = dialogueId != null ? dialogueId : "";
        savePlayer(player);
    }

    public static void clearActiveDialogue(ServerPlayer player) {
        setActiveDialogue(player, "");
        PENDING_DIALOGUE_DELAY.remove(player.getUUID());
    }

    public static void savePlayer(ServerPlayer player) {
        UUID uuid = player.getUUID();
        PlayerSaveData data = PLAYER_CACHE.computeIfAbsent(uuid, id -> {
            PlayerSaveData d = new PlayerSaveData();
            d.uuid = id.toString();
            return d;
        });
        data.dataVersion = DATA_VERSION;
        data.name = player.getGameProfile().name();
        if (PlayerClassData.hasClass(player)) {
            RpgClass cls = PlayerClassData.getPlayerClass(player);
            if (cls != null) data.selectedClass = cls.name();
        }
        data.tags = new LinkedHashSet<>(player.entityTags());
        data.lastSavedAt = Instant.now().toString();
        try {
            ensureDirs();
            Files.writeString(playersDir().resolve(uuid + ".json"), GSON.toJson(data), StandardCharsets.UTF_8);
        } catch (IOException e) {
            Sushirpg.LOGGER.warn("[SushiData] Failed to save player data for {}", uuid, e);
        }
    }

    // ── NPC Location Data ────────────────────────────────────────────────────

    private static void snapshotAndSaveNpcs(ServerLevel level) {
        AABB worldBox = new AABB(-2000, -64, -2000, 2000, 320, 2000);
        String now = Instant.now().toString();

        for (AdamNpcEntity adam : level.getEntitiesOfClass(AdamNpcEntity.class, worldBox)) {
            NpcSaveData d = new NpcSaveData();
            d.type = "adam";
            d.x = adam.getX();
            d.y = adam.getY();
            d.z = adam.getZ();
            d.yaw = adam.getYRot();
            d.pitch = adam.getXRot();
            d.questStarted = adam.isQuestStarted();
            d.lastSavedAt = now;
            NPC_CACHE.put("adam", d);
        }

        for (SebastianNpcEntity seb : level.getEntitiesOfClass(SebastianNpcEntity.class, worldBox)) {
            NpcSaveData d = new NpcSaveData();
            d.type = "sebastian";
            d.x = seb.getX();
            d.y = seb.getY();
            d.z = seb.getZ();
            d.yaw = seb.getYRot();
            d.pitch = seb.getXRot();
            d.lastSavedAt = now;
            NPC_CACHE.put("sebastian", d);
        }

        if (!NPC_CACHE.isEmpty()) {
            try {
                ensureDirs();
                Files.writeString(npcsFile(), GSON.toJson(NPC_CACHE), StandardCharsets.UTF_8);
            } catch (IOException e) {
                Sushirpg.LOGGER.warn("[SushiData] Failed to save NPC locations", e);
            }
        }
    }

    private static void loadNpcs() {
        NPC_CACHE.clear();
        if (!Files.exists(npcsFile())) return;
        try {
            String json = Files.readString(npcsFile(), StandardCharsets.UTF_8);
            Type type = new TypeToken<LinkedHashMap<String, NpcSaveData>>() {}.getType();
            Map<String, NpcSaveData> loaded = GSON.fromJson(json, type);
            if (loaded != null) NPC_CACHE.putAll(loaded);
        } catch (IOException e) {
            Sushirpg.LOGGER.warn("[SushiData] Failed to load NPC locations", e);
        }
    }

    private static void restoreNpcs(ServerLevel level) {
        AABB worldBox = new AABB(-2000, -64, -2000, 2000, 320, 2000);

        NpcSaveData adamData = NPC_CACHE.get("adam");
        if (adamData != null) {
            var existing = level.getEntitiesOfClass(AdamNpcEntity.class, worldBox);
            AdamNpcEntity adam = existing.isEmpty()
                    ? SushirpgEntities.ADAM_NPC.create(level, EntitySpawnReason.EVENT)
                    : existing.getFirst();
            if (adam != null) {
                adam.setPos(adamData.x, adamData.y, adamData.z);
                adam.setYRot(adamData.yaw);
                adam.setYHeadRot(adamData.yaw);
                adam.setXRot(adamData.pitch);
                adam.setQuestStarted(adamData.questStarted);
                if (existing.isEmpty()) {
                    level.addFreshEntity(adam);
                }
            }
        }

        NpcSaveData sebData = NPC_CACHE.get("sebastian");
        if (sebData != null) {
            var existing = level.getEntitiesOfClass(SebastianNpcEntity.class, worldBox);
            SebastianNpcEntity seb = existing.isEmpty()
                    ? SushirpgEntities.SEBASTIAN_NPC.create(level, EntitySpawnReason.EVENT)
                    : existing.getFirst();
            if (seb != null) {
                seb.setPos(sebData.x, sebData.y, sebData.z);
                seb.setYRot(sebData.yaw);
                seb.setYHeadRot(sebData.yaw);
                seb.setXRot(sebData.pitch);
                if (existing.isEmpty()) {
                    level.addFreshEntity(seb);
                }
            }
        }
    }
}
