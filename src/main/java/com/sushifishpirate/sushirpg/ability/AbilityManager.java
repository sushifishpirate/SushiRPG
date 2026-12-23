package com.sushifishpirate.sushirpg.ability;

import com.sushifishpirate.sushirpg.mana.PlayerManaManager;
import com.sushifishpirate.sushirpg.network.CastAbilityPayload;
import com.sushifishpirate.sushirpg.network.SyncCooldownPayload;
import com.sushifishpirate.sushirpg.rpgclass.PlayerClassData;
import com.sushifishpirate.sushirpg.rpgclass.RpgClass;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/**
 * Handles ability execution, cooldown timers, and network listening on the server.
 */
public final class AbilityManager {

    // UUID -> (Ability ID -> Remaining Cooldown Ticks)
    private static final Map<UUID, Map<Identifier, Integer>> COOLDOWNS = new ConcurrentHashMap<>();

    private AbilityManager() {}

    public static void register() {
        // Handle C2S cast packet
        ServerPlayNetworking.registerGlobalReceiver(CastAbilityPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> tryCast(player, payload.abilityId()));
        });

        // Tick cooldowns
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (Map.Entry<UUID, Map<Identifier, Integer>> entry : COOLDOWNS.entrySet()) {
                UUID uuid = entry.getKey();
                Map<Identifier, Integer> playerCooldowns = entry.getValue();
                if (playerCooldowns.isEmpty()) continue;

                ServerPlayer player = server.getPlayerList().getPlayer(uuid);

                for (Map.Entry<Identifier, Integer> cdEntry : playerCooldowns.entrySet()) {
                    Identifier id = cdEntry.getKey();
                    int remaining = cdEntry.getValue() - 1;
                    if (remaining <= 0) {
                        playerCooldowns.remove(id);
                        if (player != null && player.connection != null) {
                            ServerPlayNetworking.send(player, new SyncCooldownPayload(id, 0, 0));
                        }
                    } else {
                        playerCooldowns.put(id, remaining);
                    }
                }
            }
        });
    }

    public static boolean tryCast(ServerPlayer player, Identifier abilityId) {
        Ability ability = AbilityRegistry.get(abilityId);
        if (ability == null) {
            return false;
        }

        // Check Class Restriction
        RpgClass requiredClass = ability.requiredClass();
        if (requiredClass != null) {
            RpgClass playerClass = PlayerClassData.getPlayerClass(player);
            if (playerClass != requiredClass) {
                player.sendOverlayMessage(Component.literal("This ability requires the " + requiredClass.name() + " class!")
                        .withStyle(ChatFormatting.RED));
                return false;
            }
        }

        UUID uuid = player.getUUID();
        Map<Identifier, Integer> playerCooldowns = COOLDOWNS.computeIfAbsent(uuid, k -> new ConcurrentHashMap<>());

        // Check Cooldown
        int remainingCooldown = playerCooldowns.getOrDefault(abilityId, 0);
        if (remainingCooldown > 0) {
            float sec = remainingCooldown / 20.0f;
            player.sendOverlayMessage(Component.literal("Ability on cooldown! (" + String.format("%.1f", sec) + "s)")
                    .withStyle(ChatFormatting.RED));
            return false;
        }

        // Check Mana
        float currentMana = PlayerManaManager.getCurrentMana(uuid);
        if (currentMana < ability.getManaCost()) {
            player.sendOverlayMessage(Component.literal("Not enough mana! (" + (int) currentMana + "/" + ability.getManaCost() + " MP)")
                    .withStyle(ChatFormatting.AQUA));
            return false;
        }

        // Execute Ability
        boolean success = ability.execute(player);
        if (success) {
            // Consume Mana
            PlayerManaManager.consumeMana(player, ability.getManaCost());

            // Set Cooldown
            if (ability.getCooldownTicks() > 0) {
                playerCooldowns.put(abilityId, ability.getCooldownTicks());
                if (player.connection != null) {
                    ServerPlayNetworking.send(player, new SyncCooldownPayload(abilityId, ability.getCooldownTicks(), ability.getCooldownTicks()));
                }
            }
            return true;
        }

        return false;
    }

    public static int getRemainingCooldown(UUID uuid, Identifier abilityId) {
        Map<Identifier, Integer> map = COOLDOWNS.get(uuid);
        return map != null ? map.getOrDefault(abilityId, 0) : 0;
    }
}
