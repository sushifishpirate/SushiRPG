package com.sushifishpirate.sushirpg.intro;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.network.IntroNetworking;
import com.sushifishpirate.sushirpg.rpgclass.ClassManager;
import com.sushifishpirate.sushirpg.rpgclass.PlayerClassData;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

/**
 * Server authority for the introduction.
 *
 * Flow on first join:
 * 1. Check if class is selected → if not, start class selection (ClassManager)
 * 2. After class chosen → start intro cinematic
 * 3. After intro finished → player is free
 *
 * Restricts ONLY players who are currently watching intro or selecting class.
 */
public final class IntroServerManager {

    /** Extra time allowed beyond the intro length before the server releases the player. */
    private static final int TIMEOUT_GRACE_TICKS = 20 * 30;
    /** Players may skip lines, so only a tiny minimum is enforced (blocks instant spoofed packets). */
    private static final int MIN_FINISH_TICKS = IntroSequence.CLIENT_START_DELAY_TICKS;
    private static final double MAX_DRIFT_SQUARED = 0.05 * 0.05;

    private record ActiveIntro(int startTick, double x, double y, double z) {
    }

    private static final Map<UUID, ActiveIntro> ACTIVE = new HashMap<>();

    private IntroServerManager() {
    }

    public static boolean isActive(Player player) {
        return player instanceof ServerPlayer && ACTIVE.containsKey(player.getUUID());
    }

    /** Returns true if the player is restricted by intro OR class selection. */
    public static boolean isRestricted(Player player) {
        return isActive(player) || ClassManager.isSelecting(player);
    }

    public static boolean playIntro(ServerPlayer player) {
        if (ACTIVE.containsKey(player.getUUID())) {
            return false;
        }
        MinecraftServer server = ((net.minecraft.server.level.ServerLevel) player.level()).getServer();
        startIntro(player, server);
        return true;
    }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> begin(handler.getPlayer(), server));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> ACTIVE.remove(handler.getPlayer().getUUID()));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ACTIVE.clear());
        ServerTickEvents.END_SERVER_TICK.register(IntroServerManager::tick);

        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> blockWhileActive(player));
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> blockWhileActive(player));
        UseItemCallback.EVENT.register((player, level, hand) -> blockWhileActive(player));
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> blockWhileActive(player));
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> blockWhileActive(player));
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> !isRestricted(player));
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> !(entity instanceof Player p && isRestricted(p)));
    }

    private static InteractionResult blockWhileActive(Player player) {
        return isRestricted(player) ? InteractionResult.FAIL : InteractionResult.PASS;
    }

    private static void begin(ServerPlayer player, MinecraftServer server) {
        if (PlayerIntroData.isCompleted(player) || ACTIVE.containsKey(player.getUUID())) {
            return;
        }
        // Ensure player is safely placed at their starter village surface BEFORE class select or intro!
        com.sushifishpirate.sushirpg.quest.PlayerQuestData questData = player.getAttachedOrCreate(com.sushifishpirate.sushirpg.quest.PlayerQuestData.TYPE);
        com.sushifishpirate.sushirpg.quest.QuestManager.checkStarterVillageQuest(player, questData);

        // Step 1: If no class selected yet, start class selection first
        if (!PlayerClassData.hasClass(player)) {
            ClassManager.startSelection(player, server);
            return;
        }
        // Step 2: Class is selected, start intro
        startIntro(player, server);
    }

    /** Start the cinematic intro for a player. Called after class selection or directly. */
    public static void startIntro(ServerPlayer player, MinecraftServer server) {
        // Intro disabled for now (kept intact for future use)
        if (true) return;
        if (ACTIVE.containsKey(player.getUUID())) {
            return;
        }
        if (!IntroNetworking.sendStart(player)) {
            Sushirpg.LOGGER.warn("{} has no Sushi RPG client; skipping the introduction.", player.getName().getString());
            return;
        }
        player.setDeltaMovement(0, 0, 0);
        player.fallDistance = 0.0F;
        ACTIVE.put(player.getUUID(), new ActiveIntro(server.getTickCount(), player.getX(), player.getY(), player.getZ()));
        Sushirpg.LOGGER.info("Started introduction for {}.", player.getName().getString());
    }

    private static void tick(MinecraftServer server) {
        if (ACTIVE.isEmpty()) {
            return;
        }
        int timeout = IntroSequence.CLIENT_START_DELAY_TICKS + IntroSequence.totalTicks() + TIMEOUT_GRACE_TICKS;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ActiveIntro intro = ACTIVE.get(player.getUUID());
            if (intro == null) {
                continue;
            }
            if (server.getTickCount() - intro.startTick() > timeout) {
                ACTIVE.remove(player.getUUID());
                Sushirpg.LOGGER.warn("Introduction for {} timed out; releasing (not marked completed).",
                        player.getName().getString());
                continue;
            }
            if (player.containerMenu != player.inventoryMenu) {
                player.closeContainer();
            }
            player.setDeltaMovement(0, 0, 0);
            player.fallDistance = 0.0F;
            double dx = player.getX() - intro.x();
            double dy = player.getY() - intro.y();
            double dz = player.getZ() - intro.z();
            if (dx * dx + dy * dy + dz * dz > MAX_DRIFT_SQUARED) {
                player.connection.teleport(intro.x(), intro.y(), intro.z(), player.getYRot(), player.getXRot());
            }
        }
    }

    public static void onClientFinished(ServerPlayer player, MinecraftServer server) {
        ActiveIntro intro = ACTIVE.get(player.getUUID());
        if (intro == null) {
            return;
        }
        int elapsed = server.getTickCount() - intro.startTick();
        if (elapsed < MIN_FINISH_TICKS) {
            Sushirpg.LOGGER.warn("Ignoring early intro-finished packet from {} ({} of {} ticks).",
                    player.getName().getString(), elapsed, MIN_FINISH_TICKS);
            return;
        }
        ACTIVE.remove(player.getUUID());
        PlayerIntroData.markCompleted(player);
        Sushirpg.LOGGER.info("Introduction completed for {}.", player.getName().getString());
    }
}
