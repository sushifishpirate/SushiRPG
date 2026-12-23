package com.sushifishpirate.sushirpg.quest;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.intro.IntroServerManager;
import com.sushifishpirate.sushirpg.level.PlayerLevelManager;
import com.sushifishpirate.sushirpg.network.SyncQuestPayload;
import com.sushifishpirate.sushirpg.network.WaypointPayload;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.LevelData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Server-side manager for the quest system.
 *
 * <ul>
 *   <li>Only 1 quest can be active at a time.</li>
 *   <li>Quests are given via Quest NPC Villagers or commands.</li>
 *   <li>When objectives are completed, player is notified to return to the NPC.</li>
 *   <li>The NPC awards the reward and completes the quest in person.</li>
 * </ul>
 */
public final class QuestManager {

    private QuestManager() {}

    // ── Registration ──────────────────────────────────────────────────────

    public static void register() {
        // Track mob kills for quest progression
        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register(
                (ServerLevel world, Entity killer, LivingEntity killed, DamageSource source) -> {
                    ServerPlayer player = null;
                    if (killer instanceof ServerPlayer p) {
                        player = p;
                    } else if (source != null && source.getEntity() instanceof ServerPlayer p) {
                        player = p;
                    }

                    if (player != null) {
                        String mobId = BuiltInRegistries.ENTITY_TYPE.getKey(killed.getType()).toString();
                        handleKill(player, mobId);
                    }
                }
        );

        // On join: sync active quests, and spawn near village on first join
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            PlayerQuestData data = player.getAttachedOrCreate(PlayerQuestData.TYPE);
            sanitizeActiveQuests(data);

            // Starter Village Quest & spawn check
            checkStarterVillageQuest(player, data);

            syncQuests(player, data);
        });

        // Periodic distance check for visiting structures (e.g. Village)
        ServerTickEvents.END_LEVEL_TICK.register(world -> {
            for (ServerPlayer player : world.players()) {
                handleLocationTick(player);
            }
        });
    }

    /** Ensures at most 1 incomplete quest is kept in data. */
    private static void sanitizeActiveQuests(PlayerQuestData data) {
        String activeId = null;
        List<String> toRemove = new ArrayList<>();
        for (Map.Entry<String, QuestProgress> entry : data.getActiveQuests().entrySet()) {
            if (!entry.getValue().isCompleted()) {
                if (activeId == null) {
                    activeId = entry.getKey();
                } else {
                    toRemove.add(entry.getKey());
                }
            }
        }
        for (String id : toRemove) {
            data.removeQuest(id);
        }
    }

    // ── Starter Village Spawn & Quest ───────────────────────────────────

    public static void checkStarterVillageQuest(ServerPlayer player, PlayerQuestData data) {
        // Disabled auto-accepting "Sanctuary Ahead" on first join; it will be offered as a quest later.
        return;
    }

    private static void unusedCheckStarterVillageQuest(ServerPlayer player, PlayerQuestData data) {
        // If player has never completed or had any quest, or doesn't have target village
        Optional<BlockPos> targetOpt = PlayerVillageSpawnData.getTarget(player);

        if (targetOpt.isEmpty() && !data.hasAnyQuest()) {
            ServerLevel level = player.level();
            BlockPos searchOrigin = level.getRespawnData().pos();

            // Locate nearest village structure from world spawn
            BlockPos villagePos = level.findNearestMapStructure(StructureTags.VILLAGE, searchOrigin, 100, false);
            if (villagePos != null) {
                // Find a spawn position outside the village (e.g. ~100 blocks away)
                double angle = level.getRandom().nextDouble() * Math.PI * 2.0;
                double dist = 90.0 + level.getRandom().nextDouble() * 20.0;
                int targetX = (int) (villagePos.getX() + Math.cos(angle) * dist);
                int targetZ = (int) (villagePos.getZ() + Math.sin(angle) * dist);

                // Find a guaranteed safe surface location on solid ground with 2 air blocks above
                BlockPos safeSpawn = findSafeSurfaceSpawn(level, targetX, targetZ);
                if (safeSpawn == null) {
                    // Fallback to village center surface
                    safeSpawn = findSafeSurfaceSpawn(level, villagePos.getX(), villagePos.getZ());
                }

                if (safeSpawn != null) {
                    // Teleport player near the village safely on the surface
                    player.teleportTo(safeSpawn.getX() + 0.5, safeSpawn.getY(), safeSpawn.getZ() + 0.5);

                    // Update their spawn / respawn point so dying brings them back here
                    LevelData.RespawnData respawnData = LevelData.RespawnData.of(
                            level.dimension(),
                            safeSpawn,
                            player.getYRot(),
                            0.0F
                    );
                    player.setRespawnPosition(new ServerPlayer.RespawnConfig(respawnData, true), false);

                    // Store village target position
                    PlayerVillageSpawnData.setTarget(player, villagePos);

                    // Assign starter quest
                    assignQuest(player, "reach_village");

                    Sushirpg.LOGGER.info("[SushiRPG] Safely spawned {} on surface at ({}, {}, {}) near village at ({}, {})",
                            player.getName().getString(), safeSpawn.getX(), safeSpawn.getY(), safeSpawn.getZ(),
                            villagePos.getX(), villagePos.getZ());
                }
            }
        }
    }

    /**
     * Scans using Heightmap to find a guaranteed open-air surface block.
     */
    private static BlockPos findSafeSurfaceSpawn(ServerLevel level, int centerX, int centerZ) {
        int[][] offsets = {
                {0, 0}, {3, 0}, {-3, 0}, {0, 3}, {0, -3}, {5, 5}, {-5, -5}
        };

        ServerChunkCache chunkCache = level.getChunkSource();

        for (int[] offset : offsets) {
            int x = centerX + offset[0];
            int z = centerZ + offset[1];

            int chunkX = SectionPos.blockToSectionCoord(x);
            int chunkZ = SectionPos.blockToSectionCoord(z);
            chunkCache.getChunk(chunkX, chunkZ, ChunkStatus.FULL, true);

            int surfaceY = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (surfaceY > level.getMinY()) {
                BlockPos feet = new BlockPos(x, surfaceY, z);
                BlockPos head = feet.above();

                // Both feet and head space must have no collision and not be damaging
                if (level.getBlockState(feet).getCollisionShape(level, feet).isEmpty()
                        && level.getBlockState(head).getCollisionShape(level, head).isEmpty()
                        && level.getFluidState(feet).isEmpty()) {
                    return feet;
                }
            }
        }

        return null;
    }

    private static void handleLocationTick(ServerPlayer player) {
        PlayerQuestData data = player.getAttachedOrCreate(PlayerQuestData.TYPE);
        QuestProgress progress = data.getProgress("reach_village");
        if (progress == null || progress.isCompleted()) return;

        Optional<BlockPos> villageOpt = PlayerVillageSpawnData.getTarget(player);
        if (villageOpt.isEmpty()) return;

        BlockPos village = villageOpt.get();
        double dx = player.getX() - village.getX();
        double dz = player.getZ() - village.getZ();
        double distSq = dx * dx + dz * dz;

        // Within 40 blocks of the village center -> Quest completed!
        if (distSq <= 40.0 * 40.0) {
            progress.incrementProgress("visit_village");

            // Complete immediately
            claimQuestReward(player, "reach_village");

            // Clear target village so compass turns off
            PlayerVillageSpawnData.clearTarget(player);
            syncWaypoint(player, Optional.empty());
        }
    }

    private static void syncWaypoint(ServerPlayer player, Optional<BlockPos> pos) {
        if (ServerPlayNetworking.canSend(player, WaypointPayload.TYPE)) {
            ServerPlayNetworking.send(player, new WaypointPayload(pos));
        }
    }

    // ── Quest assignment ──────────────────────────────────────────────────

    /**
     * Assigns a quest to the player.
     *
     * @return 1 on success, -1 if quest not found, -2 if player already has an active quest.
     */
    public static int assignQuest(ServerPlayer player, String questId) {
        Quest quest = QuestRegistry.get(questId);
        if (quest == null) {
            return -1;
        }

        PlayerQuestData data = player.getAttachedOrCreate(PlayerQuestData.TYPE);
        if (data.hasActiveQuest()) {
            return -2;
        }

        data.startQuest(quest.id());
        syncQuests(player, data);

        // Feedback to player
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 40, 15));
        player.connection.send(new ClientboundSetTitleTextPacket(
                Component.literal("§6§lNEW QUEST!")
        ));
        player.connection.send(new ClientboundSetSubtitleTextPacket(
                Component.literal("§e" + quest.title())
        ));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.8f, 1.2f);



        Sushirpg.LOGGER.info("[SushiRPG] Assigned quest '{}' to {}", quest.id(), player.getName().getString());
        return 1;
    }

    /** Clears all active quests for the player. */
    public static void clearQuests(ServerPlayer player) {
        PlayerQuestData data = player.getAttachedOrCreate(PlayerQuestData.TYPE);
        data.clearAll();
        syncQuests(player, data);

    }

    // ── Kill tracking ──────────────────────────────────────────────────────

    private static void handleKill(ServerPlayer player, String mobId) {
        PlayerQuestData data = player.getAttachedOrCreate(PlayerQuestData.TYPE);
        boolean updated = false;

        for (Map.Entry<String, QuestProgress> entry : data.getActiveQuests().entrySet()) {
            QuestProgress progress = entry.getValue();
            if (progress.isCompleted()) continue;

            Quest quest = QuestRegistry.get(entry.getKey());
            if (quest == null) continue;

            boolean wasMetBefore = progress.areAllObjectivesMet(quest);

            for (QuestObjective obj : quest.objectives()) {
                if (obj.type() != ObjectiveType.KILL) continue;
                if (!obj.target().equals(mobId)) continue;

                int current = progress.getProgress(obj.id());
                if (current < obj.requiredCount()) {
                    progress.incrementProgress(obj.id());
                    updated = true;

                    int newCount = progress.getProgress(obj.id());
                    player.sendSystemMessage(Component.literal("§6§l[Quest] §f"
                            + obj.description() + " §e(" + newCount + "/" + obj.requiredCount() + ")"));
                }
            }

            // Check if objectives just now became fulfilled
            boolean isMetNow = progress.areAllObjectivesMet(quest);
            if (!wasMetBefore && isMetNow) {
                // Fanfare: Objectives completed! Return to Quest Giver
                player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 45, 15));
                player.connection.send(new ClientboundSetTitleTextPacket(
                        Component.literal("§a§lOBJECTIVES COMPLETE!")
                ));
                player.connection.send(new ClientboundSetSubtitleTextPacket(
                        Component.literal("§eReturn to the Quest Giver to claim your reward.")
                ));
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8f, 1.2f);
                player.sendSystemMessage(Component.literal("§aAll objectives fulfilled! Return to the Villager to turn in your quest."));
            }
        }

        if (updated) {
            syncQuests(player, data);
        }
    }

    // ── Claim Reward (In-Person NPC Hand-in) ───────────────────────────────

    public static boolean claimQuestReward(ServerPlayer player, String questId) {
        PlayerQuestData data = player.getAttachedOrCreate(PlayerQuestData.TYPE);
        QuestProgress progress = data.getProgress(questId);
        Quest quest = QuestRegistry.get(questId);

        if (progress == null || quest == null) return false;
        if (!progress.areAllObjectivesMet(quest)) return false;

        // Visual and auditory celebration
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 50, 20));
        player.connection.send(new ClientboundSetTitleTextPacket(
                Component.literal("§6§lQUEST COMPLETE!")
        ));
        player.connection.send(new ClientboundSetSubtitleTextPacket(
                Component.literal("§e" + quest.title())
        ));

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0f, 1.0f);

        player.sendSystemMessage(Component.literal("§aTurned in quest: §e§l" + quest.title() + "§a!"));

        // Award Experience
        if (quest.xpReward() > 0) {
            PlayerLevelManager.addXp(player, quest.xpReward());
            player.sendSystemMessage(Component.literal("§bReward: §e+" + quest.xpReward() + " Experience"));
        }

        // Award Items
        giveQuestItems(player, quest);

        // Remove quest so HUD disappears completely
        data.removeQuest(quest.id());
        syncQuests(player, data);

        Sushirpg.LOGGER.info("[SushiRPG] {} claimed reward for quest '{}'!", player.getName().getString(), quest.id());
        return true;
    }

    private static void giveQuestItems(ServerPlayer player, Quest quest) {
        for (String rewardStr : quest.itemRewards()) {
            ItemStack stack = parseRewardItem(rewardStr);
            if (!stack.isEmpty()) {
                boolean added = player.getInventory().add(stack);
                if (!added) {
                    ItemEntity itemEntity = new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), stack);
                    player.level().addFreshEntity(itemEntity);
                }
                player.sendSystemMessage(Component.literal("§bReceived: §f" + rewardStr));
            }
        }
    }

    private static ItemStack parseRewardItem(String text) {
        String lower = text.toLowerCase();
        int count = 1;
        if (lower.contains("x ")) {
            String[] parts = lower.split("x ", 2);
            try {
                count = Integer.parseInt(parts[0].trim());
            } catch (NumberFormatException ignored) {}
            lower = parts[1].trim();
        }

        if (lower.contains("emerald")) return new ItemStack(Items.EMERALD, count);
        if (lower.contains("bread")) return new ItemStack(Items.BREAD, count);
        if (lower.contains("arrow")) return new ItemStack(Items.ARROW, count);
        if (lower.contains("bow")) return new ItemStack(Items.BOW, count);
        if (lower.contains("beef")) return new ItemStack(Items.COOKED_BEEF, count);
        if (lower.contains("gunpowder")) return new ItemStack(Items.GUNPOWDER, count);
        if (lower.contains("iron ingot")) return new ItemStack(Items.IRON_INGOT, count);
        if (lower.contains("torch")) return new ItemStack(Items.TORCH, count);
        if (lower.contains("string")) return new ItemStack(Items.STRING, count);
        if (lower.contains("golden apple")) return new ItemStack(Items.GOLDEN_APPLE, count);
        if (lower.contains("iron sword")) return new ItemStack(Items.IRON_SWORD, count);

        return ItemStack.EMPTY;
    }

    // ── Sync ──────────────────────────────────────────────────────────────

    public static void syncQuests(ServerPlayer player, PlayerQuestData data) {
        if (!ServerPlayNetworking.canSend(player, SyncQuestPayload.TYPE)) return;

        List<SyncQuestPayload.QuestEntry> entries = new ArrayList<>();
        for (Map.Entry<String, QuestProgress> entry : data.getActiveQuests().entrySet()) {
            Quest quest = QuestRegistry.get(entry.getKey());
            if (quest == null) continue;

            QuestProgress progress = entry.getValue();
            if (progress.isCompleted()) continue;

            boolean allMet = progress.areAllObjectivesMet(quest);

            List<SyncQuestPayload.ObjectiveEntry> objEntries = new ArrayList<>();
            for (QuestObjective obj : quest.objectives()) {
                int cur = progress.getProgress(obj.id());
                boolean objDone = cur >= obj.requiredCount();
                objEntries.add(new SyncQuestPayload.ObjectiveEntry(
                        obj.id(),
                        obj.description(),
                        cur,
                        obj.requiredCount(),
                        objDone
                ));
            }

            entries.add(new SyncQuestPayload.QuestEntry(
                    quest.id(),
                    quest.title(),
                    quest.description(),
                    progress.isCompleted(),
                    allMet,
                    objEntries,
                    quest.xpReward(),
                    quest.itemRewards()
            ));
        }

        ServerPlayNetworking.send(player, new SyncQuestPayload(entries));

        // Sync active waypoint if reach_village is active
        if (data.hasQuest("reach_village")) {
            syncWaypoint(player, PlayerVillageSpawnData.getTarget(player));
        } else {
            syncWaypoint(player, Optional.empty());
        }
    }

    public static void syncQuests(ServerPlayer player) {
        syncQuests(player, player.getAttachedOrCreate(PlayerQuestData.TYPE));
    }
}
