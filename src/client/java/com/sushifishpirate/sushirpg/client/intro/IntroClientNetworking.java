package com.sushifishpirate.sushirpg.client.intro;

import com.sushifishpirate.sushirpg.network.StartIntroPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Client-only wiring: receive the start packet, tick the intro, clean up on disconnect. */
public final class IntroClientNetworking {

    private IntroClientNetworking() {
    }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(StartIntroPayload.TYPE,
                (payload, context) -> IntroManager.start(context.client()));
        ClientTickEvents.END_CLIENT_TICK.register(IntroManager::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> IntroManager.reset(client));
    }
}
