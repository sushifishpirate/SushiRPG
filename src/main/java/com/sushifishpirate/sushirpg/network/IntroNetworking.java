package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.intro.IntroServerManager;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

/** Common-side networking: payload registration, the server receiver, and the start packet. */
public final class IntroNetworking {

    private IntroNetworking() {
    }

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(StartIntroPayload.TYPE, StartIntroPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(IntroFinishedPayload.TYPE, IntroFinishedPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(IntroFinishedPayload.TYPE,
                (payload, context) -> IntroServerManager.onClientFinished(context.player(), context.server()));
    }

    /** @return false if the client does not have the mod, so the intro could not be started */
    public static boolean sendStart(ServerPlayer player) {
        // Intro disabled for now
        if (true) return false;
        if (!ServerPlayNetworking.canSend(player, StartIntroPayload.TYPE)) {
            return false;
        }
        ServerPlayNetworking.send(player, new StartIntroPayload());
        return true;
    }
}
