package com.sushifishpirate.sushirpg.client.stats;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

/**
 * Keybinding [L] to open the RPG Stats Menu.
 */
public final class ClientStatsInput {

    private static KeyMapping openStatsKey;

    private ClientStatsInput() {}

    public static void register() {
        openStatsKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.sushirpg.open_stats_menu",
                InputConstants.KEY_L, // Default key [L]
                KeyMapping.Category.GAMEPLAY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openStatsKey.consumeClick()) {
                if (client.player != null && client.gui.screen() == null) {
                    client.gui.setScreen(new StatsScreen());
                }
            }
        });
    }
}
