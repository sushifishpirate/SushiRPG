package com.sushifishpirate.sushirpg.mixin.client;

import com.sushifishpirate.sushirpg.client.ability.ShadowburstCutsceneManager;
import com.sushifishpirate.sushirpg.client.dungeon.DungeonCutsceneManager;
import com.sushifishpirate.sushirpg.client.quest.MonsterCampCutsceneClient;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hides the player's first-person hand and held item during any active cutscene.
 */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class FirstPersonHandsMixin {

    @Inject(method = "submitHandsWithItems", at = @At("HEAD"), cancellable = true)
    private void sushirpg$hideHandDuringCutscene(CallbackInfo ci) {
        if (MonsterCampCutsceneClient.isActive()
                || DungeonCutsceneManager.isActive()
                || ShadowburstCutsceneManager.isActive()) {
            ci.cancel();
        }
    }
}
