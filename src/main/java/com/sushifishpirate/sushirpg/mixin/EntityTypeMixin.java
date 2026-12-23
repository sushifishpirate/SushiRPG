package com.sushifishpirate.sushirpg.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ensures that /summon tab-completion suggestions ONLY show Sushi RPG custom mobs.
 */
@Mixin(EntityType.class)
public abstract class EntityTypeMixin {

    @Inject(method = "canSummon", at = @At("HEAD"), cancellable = true)
    private void sushirpg$onlyAllowCustomMobsInSummon(CallbackInfoReturnable<Boolean> cir) {
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey((EntityType<?>)(Object)this);
        if (id != null && !id.getNamespace().equals("sushirpg")) {
            cir.setReturnValue(false);
        }
    }
}
