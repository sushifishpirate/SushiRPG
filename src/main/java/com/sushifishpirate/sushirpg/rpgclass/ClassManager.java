package com.sushifishpirate.sushirpg.rpgclass;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.intro.IntroServerManager;
import com.sushifishpirate.sushirpg.network.ClassNetworking;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Server-side manager for the class selection flow.
 * Tracks which players are currently selecting a class, freezes them, and
 * transitions to the intro once selection is complete.
 */
public final class ClassManager {

    private static final double MAX_DRIFT_SQUARED = 0.05 * 0.05;

    private record SelectingState(int startTick, double x, double y, double z) {
    }

    private static final Map<UUID, SelectingState> SELECTING = new HashMap<>();

    private ClassManager() {
    }

    /** Returns true if the player is currently in the class selection screen. */
    public static boolean isSelecting(Player player) {
        return player instanceof ServerPlayer && SELECTING.containsKey(player.getUUID());
    }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            if (PlayerClassData.hasClass(player)) {
                RpgClass rpgClass = PlayerClassData.getPlayerClass(player);
                if (rpgClass != null) {
                    ClassNetworking.syncClassToClient(player, rpgClass.name());
                }
            } else {
                ClassNetworking.syncClassToClient(player, "");
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                SELECTING.remove(handler.getPlayer().getUUID()));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> SELECTING.clear());
        ServerTickEvents.END_SERVER_TICK.register(ClassManager::tick);
    }

    /** Begin class selection for a player (called by IntroServerManager). */
    public static void startSelection(ServerPlayer player, MinecraftServer server) {
        if (SELECTING.containsKey(player.getUUID())) {
            return;
        }
        if (!ClassNetworking.sendStartSelection(player)) {
            Sushirpg.LOGGER.warn("{} has no Sushi RPG client; skipping class selection.",
                    player.getName().getString());
            return;
        }
        player.setDeltaMovement(0, 0, 0);
        player.fallDistance = 0.0F;
        SELECTING.put(player.getUUID(), new SelectingState(server.getTickCount(), player.getX(), player.getY(), player.getZ()));
        Sushirpg.LOGGER.info("Started class selection for {}.", player.getName().getString());
    }

    public static boolean forceStartSelection(ServerPlayer player) {
        if (SELECTING.containsKey(player.getUUID())) {
            return false;
        }
        if (!ClassNetworking.sendStartSelection(player)) {
            return false;
        }
        MinecraftServer server = ((net.minecraft.server.level.ServerLevel) player.level()).getServer();
        player.setDeltaMovement(0, 0, 0);
        player.fallDistance = 0.0F;
        SELECTING.put(player.getUUID(), new SelectingState(server.getTickCount(), player.getX(), player.getY(), player.getZ()));
        Sushirpg.LOGGER.info("Force started class selection for {}.", player.getName().getString());
        return true;
    }

    /** Called when client sends the chosen class. */
    public static void onClassChosen(ServerPlayer player, MinecraftServer server, String className) {
        if (!SELECTING.containsKey(player.getUUID())) {
            Sushirpg.LOGGER.warn("Ignoring class-chosen packet from {} (not in selection).",
                    player.getName().getString());
            return;
        }
        RpgClass rpgClass = RpgClass.fromString(className);
        if (rpgClass == null) {
            Sushirpg.LOGGER.warn("Invalid class '{}' from {}.", className, player.getName().getString());
            return;
        }
        SELECTING.remove(player.getUUID());
        PlayerClassData.setPlayerClass(player, rpgClass);
        ClassNetworking.syncClassToClient(player, rpgClass.name());
        Sushirpg.LOGGER.info("{} chose class: {}", player.getName().getString(), rpgClass.name());

        // Now start the intro
        IntroServerManager.startIntro(player, server);
    }

    private static void tick(MinecraftServer server) {
        if (SELECTING.isEmpty()) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            SelectingState state = SELECTING.get(player.getUUID());
            if (state == null) {
                continue;
            }
            player.setDeltaMovement(0, 0, 0);
            player.fallDistance = 0.0F;
            // Freeze position completely
            double dx = player.getX() - state.x();
            double dy = player.getY() - state.y();
            double dz = player.getZ() - state.z();
            if (dx * dx + dy * dy + dz * dz > MAX_DRIFT_SQUARED) {
                player.connection.teleport(state.x(), state.y(), state.z(),
                        player.getYRot(), player.getXRot());
            }
            // Close any menus
            if (player.containerMenu != player.inventoryMenu) {
                player.closeContainer();
            }
        }
    }
}
