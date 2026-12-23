package com.sushifishpirate.sushirpg.client.ability;

import com.mojang.blaze3d.platform.InputConstants;
import com.sushifishpirate.sushirpg.ability.assassin.ShadowStepAbility;
import com.sushifishpirate.sushirpg.ability.assassin.ShadowburstAbility;
import com.sushifishpirate.sushirpg.client.rpgclass.ClientClassManager;
import com.sushifishpirate.sushirpg.network.CastAbilityPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

/**
 * Keybindings and trigger handling for RPG Abilities.
 */
public final class ClientAbilityInput {

    private static KeyMapping castAbilityKey;
    private static KeyMapping castAbility2Key;

    private ClientAbilityInput() {}

    public static void register() {
        castAbilityKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.sushirpg.cast_class_ability",
                InputConstants.KEY_R, // Default key [R]
                KeyMapping.Category.GAMEPLAY
        ));
        castAbility2Key = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.sushirpg.cast_class_ability_2",
                InputConstants.KEY_V, // Default key [V]
                KeyMapping.Category.GAMEPLAY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (castAbilityKey.consumeClick()) {
                if (client.player != null && client.gui.screen() == null) {
                    if (ClientClassManager.isAssassin()) {
                        castAbility(ShadowStepAbility.ID);
                    }
                }
            }
            while (castAbility2Key.consumeClick()) {
                if (client.player != null && client.gui.screen() == null) {
                    if (ClientClassManager.isAssassin()) {
                        castAbility(ShadowburstAbility.ID);
                    }
                }
            }
        });
    }

    public static void castAbility(Identifier abilityId) {
        ClientPlayNetworking.send(new CastAbilityPayload(abilityId));
    }
}
