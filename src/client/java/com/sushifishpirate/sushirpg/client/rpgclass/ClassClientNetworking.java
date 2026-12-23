package com.sushifishpirate.sushirpg.client.rpgclass;

import com.sushifishpirate.sushirpg.network.StartClassSelectionPayload;
import com.sushifishpirate.sushirpg.network.SyncClassPayload;
import com.sushifishpirate.sushirpg.rpgclass.RpgClass;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

/** Client-only wiring: receive the class selection start packet and open the screen. */
public final class ClassClientNetworking {

    private ClassClientNetworking() {
    }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(StartClassSelectionPayload.TYPE,
                (payload, context) -> {
                    context.client().execute(() -> {
                        Minecraft mc = context.client();
                        mc.gui.setScreen(new ClassSelectionScreen());
                    });
                });

        ClientPlayNetworking.registerGlobalReceiver(SyncClassPayload.TYPE,
                (payload, context) -> {
                    context.client().execute(() -> {
                        RpgClass rpgClass = RpgClass.fromString(payload.className());
                        ClientClassManager.setClass(rpgClass);
                    });
                });
    }
}
