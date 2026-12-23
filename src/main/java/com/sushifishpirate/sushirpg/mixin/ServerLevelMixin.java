package com.sushifishpirate.sushirpg.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Enemy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hard blocks vanilla hostile mobs from spawning or existing in the world.
 * Only Sushi RPG custom mobs are allowed.
 */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {

    @Inject(method = "addEntity", at = @At("HEAD"), cancellable = true)
    private void sushirpg$blockVanillaMonsters(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof Enemy || entity.getType().getCategory() == MobCategory.MONSTER) {
            Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
            if (id != null && !id.getNamespace().equals("sushirpg")) {
                cir.setReturnValue(false);
            }
        }
    }
}
