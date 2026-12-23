package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.rpgclass.ClassManager;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

/** Common-side networking for the class selection system. */
public final class ClassNetworking {

    private ClassNetworking() {
    }

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(StartClassSelectionPayload.TYPE, StartClassSelectionPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SyncClassPayload.TYPE, SyncClassPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ClassChosenPayload.TYPE, ClassChosenPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ClassChosenPayload.TYPE,
                (payload, context) -> ClassManager.onClassChosen(context.player(), context.server(), payload.className()));
    }

    public static void syncClassToClient(ServerPlayer player, String className) {
        if (ServerPlayNetworking.canSend(player, SyncClassPayload.TYPE)) {
            ServerPlayNetworking.send(player, new SyncClassPayload(className != null ? className : ""));
        }
    }

    /** @return false if the client does not have the mod */
    public static boolean sendStartSelection(ServerPlayer player) {
        if (!ServerPlayNetworking.canSend(player, StartClassSelectionPayload.TYPE)) {
            return false;
        }
        ServerPlayNetworking.send(player, new StartClassSelectionPayload());
        return true;
    }
}
