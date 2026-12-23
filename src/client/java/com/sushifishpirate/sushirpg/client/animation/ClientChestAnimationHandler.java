package com.sushifishpirate.sushirpg.client.animation;

import com.sushifishpirate.sushirpg.item.SushirpgItems;
import com.sushifishpirate.sushirpg.network.TriggerChestAnimPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

/**
 * Handles client-side triggering of the Totem Pop Screen Animation with custom 3D chest items!
 */
public final class ClientChestAnimationHandler {

    private ClientChestAnimationHandler() {}

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(TriggerChestAnimPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                LocalPlayer player = Minecraft.getInstance().player;
                if (player == null) return;

                ItemStack itemStack;
                if ("riftwake".equalsIgnoreCase(payload.chestKey())) {
                    itemStack = new ItemStack(SushirpgItems.RIFTWAKE_COFFER);
                } else {
                    itemStack = new ItemStack(SushirpgItems.RIFTWAKE_COFFER);
                }

                // 1. Totem Pop Sound + Additional epic chimes (no particles for now)
                if (player.level() != null) {
                    player.level().playLocalSound(
                            player.getX(), player.getY(), player.getZ(),
                            SoundEvents.TOTEM_USE, player.getSoundSource(),
                            1.0f, 1.0f, false
                    );
                    player.level().playLocalSound(
                            player.getX(), player.getY(), player.getZ(),
                            SoundEvents.PLAYER_LEVELUP, player.getSoundSource(),
                            0.8f, 1.5f, false
                    );
                }

                // Trigger native vanilla Totem-of-Undying full-screen activation animation!
                player.displayItemActivation(itemStack);
            });
        });

        // 2. Client-side attack callback to reliably capture Left-Click on chest hitboxes
        net.fabricmc.fabric.api.event.player.AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (level.isClientSide() && entity instanceof net.minecraft.world.entity.Interaction interaction) {
                ClientPlayNetworking.send(new com.sushifishpirate.sushirpg.network.AttackChestPayload(interaction.getUUID()));
                return net.minecraft.world.InteractionResult.SUCCESS;
            }
            return net.minecraft.world.InteractionResult.PASS;
        });
    }
}
