package com.sushifishpirate.sushirpg.item;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles instant-heal right-click consumption for custom SushiRPG potions
 * with a shared 10-second cooldown across all potion types.
 */
public final class PotionUseManager {

    private static final long COOLDOWN_MS = 10_000L;
    private static final Map<UUID, Long> LAST_USED_MS = new ConcurrentHashMap<>();

    private PotionUseManager() {}

    private static float getHealAmount(Item item) {
        if (item == SushirpgItems.POTION_MINOR) return 2.0F;    // 1 heart
        if (item == SushirpgItems.POTION_SMALL) return 4.0F;    // 2 hearts
        if (item == SushirpgItems.POTION_LARGE) return 6.0F;    // 3 hearts
        if (item == SushirpgItems.POTION_SUPERIOR) return 8.0F; // 4 hearts
        if (item == SushirpgItems.POTION_ETERNAL) return 10.0F; // 5 hearts
        return 0.0F;
    }

    public static void register() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            float heal = getHealAmount(stack.getItem());
            if (heal <= 0.0F) {
                return InteractionResult.PASS;
            }

            if (world.isClientSide()) {
                return InteractionResult.SUCCESS;
            }

            long now = System.currentTimeMillis();
            long last = LAST_USED_MS.getOrDefault(player.getUUID(), 0L);
            long remainingMs = COOLDOWN_MS - (now - last);
            if (remainingMs > 0) {
                double secs = Math.ceil(remainingMs / 100.0) / 10.0;
                player.sendOverlayMessage(Component.literal("§cPotion on cooldown! §7(" + secs + "s)"));
                return InteractionResult.FAIL;
            }

            LAST_USED_MS.put(player.getUUID(), now);
            player.heal(heal);
            stack.shrink(1);

            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8F, 1.1F);

            int hearts = (int) (heal / 2.0F);
            player.sendOverlayMessage(Component.literal("§a+" + hearts + (hearts == 1 ? " Heart" : " Hearts") + " §7(10s cooldown)"));
            return InteractionResult.SUCCESS;
        });
    }
}
