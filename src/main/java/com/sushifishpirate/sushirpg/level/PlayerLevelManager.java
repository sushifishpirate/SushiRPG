package com.sushifishpirate.sushirpg.level;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.network.SyncLevelPayload;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

/**
 * Server authority managing player custom Level and XP progression.
 */
public final class PlayerLevelManager {

    private PlayerLevelManager() {
    }

    public static void register() {
        MobXpConfig.load();

        // Award custom XP when a player defeats a mob
        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((level, killer, killedEntity, damageSource) -> {
            ServerPlayer player = null;
            if (killer instanceof ServerPlayer p) {
                player = p;
            } else if (damageSource != null && damageSource.getEntity() instanceof ServerPlayer p) {
                player = p;
            }

            if (player != null && !(killedEntity instanceof Player)) {
                long xp = MobXpConfig.getXpFor(killedEntity.getType());
                if (xp > 0) {
                    addXp(player, xp);
                }
            }
        });

        // Sync data when player joins the world
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            sync(handler.getPlayer(), false);
        });

        // Re-sync data after respawn (preserves level and XP across death)
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            sync(newPlayer, false);
        });
    }

    public static void addXp(ServerPlayer player, long amount) {
        if (amount <= 0) {
            return;
        }

        PlayerLevelData.LevelProgress current = PlayerLevelData.get(player);
        int level = current.level();
        long xp = current.xp() + amount;
        boolean leveledUp = false;

        // Check for level ups up to max cap
        while (level < LevelCurve.MAX_LEVEL_CAP) {
            long needed = LevelCurve.requiredXpForTargetLevel(level + 1);
            if (xp >= needed) {
                xp -= needed;
                level++;
                leveledUp = true;
            } else {
                break;
            }
        }

        // If at or above max level, clamp XP to cap requirement
        if (level >= LevelCurve.MAX_LEVEL_CAP) {
            long capRequirement = LevelCurve.requiredXpForTargetLevel(LevelCurve.MAX_LEVEL_CAP);
            xp = Math.min(xp, capRequirement);
        }

        PlayerLevelData.set(player, new PlayerLevelData.LevelProgress(level, xp));

        if (leveledUp) {
            onLevelUp(player, level);
            com.sushifishpirate.sushirpg.stats.PlayerStatsManager.onLevelUp(player);
        }

        sync(player, leveledUp);
    }

    public static void setLevel(ServerPlayer player, int newLevel) {
        int target = Math.max(0, Math.min(newLevel, LevelCurve.MAX_LEVEL_CAP));
        long xp = target >= LevelCurve.MAX_LEVEL_CAP
                ? LevelCurve.requiredXpForTargetLevel(LevelCurve.MAX_LEVEL_CAP)
                : 0L;
        PlayerLevelData.set(player, new PlayerLevelData.LevelProgress(target, xp));
        sync(player, false);
    }

    public static void setXp(ServerPlayer player, long xp) {
        PlayerLevelData.LevelProgress current = PlayerLevelData.get(player);
        long clamped = Math.max(0, xp);
        PlayerLevelData.set(player, new PlayerLevelData.LevelProgress(current.level(), clamped));
        // Check if this XP causes level up
        addXp(player, 0L);
    }

    private static void onLevelUp(ServerPlayer player, int newLevel) {
        Sushirpg.LOGGER.info("Player {} reached Level {}!", player.getScoreboardName(), newLevel);

        // Display cinematic "Leveled up" title and subtitle on screen
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 50, 20));
        player.connection.send(new ClientboundSetTitleTextPacket(
                Component.literal("Leveled up").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)));
        player.connection.send(new ClientboundSetSubtitleTextPacket(
                Component.literal("Reached Level " + newLevel).withStyle(ChatFormatting.YELLOW)));

        // Play level-up sound at player location
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0f, 1.0f);

        player.sendSystemMessage(Component.literal("§aLeveled up! You are now §eLevel " + newLevel + "§a."));
    }

    public static void sync(ServerPlayer player, boolean leveledUp) {
        if (!ServerPlayNetworking.canSend(player, SyncLevelPayload.TYPE)) {
            return;
        }

        PlayerLevelData.LevelProgress progress = PlayerLevelData.get(player);
        long requiredXp = LevelCurve.requiredXpForTargetLevel(Math.min(progress.level() + 1, LevelCurve.MAX_LEVEL_CAP));
        ServerPlayNetworking.send(player, new SyncLevelPayload(
                progress.level(),
                progress.xp(),
                requiredXp,
                LevelCurve.MAX_LEVEL_CAP,
                leveledUp
        ));
    }
}
