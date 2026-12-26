package com.sushifishpirate.sushirpg.client.npc;

import com.sushifishpirate.sushirpg.network.OpenDialoguePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;

public final class NpcClientNetworking {

    private NpcClientNetworking() {}

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(OpenDialoguePayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.level == null) return;

                Entity entity = mc.level.getEntity(payload.villagerId());
                Villager villager = (entity instanceof Villager v) ? v : null;

                mc.gui.setScreen(new NpcDialogueScreen(
                        villager,
                        payload.villagerId(),
                        payload.npcName(),
                        payload.questId(),
                        payload.dialogueState(),
                        payload.dialogueLines()
                ));
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(com.sushifishpirate.sushirpg.network.OpenAdamDialoguePayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.level != null) {
                    mc.gui.setScreen(new AdamDialogueScreen());
                }
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(com.sushifishpirate.sushirpg.network.OpenAdamQuest2Stage1Payload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.level != null) {
                    mc.gui.setScreen(new AdamDialogueScreen(1));
                }
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(com.sushifishpirate.sushirpg.network.OpenAdamQuest2Stage2Payload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.level != null) {
                    mc.gui.setScreen(new AdamDialogueScreen(2));
                }
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(com.sushifishpirate.sushirpg.network.OpenAdamQuest2Stage3Payload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.level != null) {
                    mc.gui.setScreen(new AdamDialogueScreen(3));
                }
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(com.sushifishpirate.sushirpg.network.OpenSebastianDialoguePayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.level != null) {
                    mc.gui.setScreen(new SebastianDialogueScreen());
                }
            });
        });
    }
}
