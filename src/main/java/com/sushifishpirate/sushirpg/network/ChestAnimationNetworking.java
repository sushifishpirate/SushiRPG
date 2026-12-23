package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.item.SushirpgItems;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

/**
 * Common networking registration for chest pop animations.
 */
public final class ChestAnimationNetworking {

    private ChestAnimationNetworking() {}

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(TriggerChestAnimPayload.TYPE, TriggerChestAnimPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(AttackChestPayload.TYPE, AttackChestPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(AttackChestPayload.TYPE, (payload, context) -> {
            context.server().execute(() -> {
                com.sushifishpirate.sushirpg.loot.DroppedChestManager.handleChestInteractByUuid(payload.interactionUuid(), context.player(), context.player().getMainHandItem());
            });
        });
    }

    public static void triggerForPlayer(ServerPlayer player, String chestKey) {
        if (ServerPlayNetworking.canSend(player, TriggerChestAnimPayload.TYPE)) {
            ServerPlayNetworking.send(player, new TriggerChestAnimPayload(chestKey));
        }
    }
}
