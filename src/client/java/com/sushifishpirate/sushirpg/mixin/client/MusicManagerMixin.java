package com.sushifishpirate.sushirpg.mixin.client;

import net.minecraft.client.sounds.MusicManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Disables all default Minecraft background music everywhere.
 */
@Mixin(MusicManager.class)
public class MusicManagerMixin {

    @Inject(method = "tick()V", at = @At("HEAD"), cancellable = true)
    private void sushirpg$disableDefaultMusic(CallbackInfo ci) {
        ci.cancel();
    }
}
