package com.sushifishpirate.sushirpg.mixin.client;

import com.sushifishpirate.sushirpg.client.ability.ShadowburstCutsceneManager;
import com.sushifishpirate.sushirpg.client.dungeon.DungeonCutsceneManager;
import com.sushifishpirate.sushirpg.client.quest.MonsterCampCutsceneClient;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {

    @Inject(method = "turnPlayer(D)V", at = @At("HEAD"), cancellable = true)
    private void sushirpg$lockMouseDuringCutscene(double d, CallbackInfo ci) {
        if (ShadowburstCutsceneManager.isActive() || MonsterCampCutsceneClient.isActive() || DungeonCutsceneManager.isActive()) {
            ci.cancel();
        }
    }
}
