package com.sushifishpirate.sushirpg.mixin.client;

import com.sushifishpirate.sushirpg.client.ability.ShadowburstCutsceneManager;
import com.sushifishpirate.sushirpg.client.sound.TitleMusicManager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ensures Minecraft enables entity outline rendering for dropped ItemEntities,
 * and locks keybind handling during the Shadowburst cutscene.
 */
@Mixin(Minecraft.class)
public class MinecraftMixin {

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void sushirpg$tickTitleMusic(CallbackInfo ci) {
        TitleMusicManager.tick();
    }

    @Inject(method = "handleKeybinds()V", at = @At("HEAD"), cancellable = true)
    private void sushirpg$lockKeybindsDuringCutscene(CallbackInfo ci) {
        if (ShadowburstCutsceneManager.isActive()) {
            ci.cancel();
        }
    }

    @Inject(method = "shouldEntityAppearGlowing(Lnet/minecraft/world/entity/Entity;)Z",
            at = @At("HEAD"), cancellable = true)
    private void sushirpg$itemEntityAlwaysGlow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof ItemEntity
                || entity instanceof com.sushifishpirate.sushirpg.entity.AdamNpcEntity
                || entity instanceof com.sushifishpirate.sushirpg.entity.SebastianNpcEntity) {
            cir.setReturnValue(true);
        }
    }
}
