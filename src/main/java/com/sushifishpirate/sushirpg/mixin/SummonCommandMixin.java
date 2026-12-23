package com.sushifishpirate.sushirpg.mixin;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.SummonCommand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hard blocks summoning any non-Sushi RPG entity via /summon.
 */
@Mixin(SummonCommand.class)
public abstract class SummonCommandMixin {

    private static final SimpleCommandExceptionType ERROR_NOT_SUSHIRPG =
            new SimpleCommandExceptionType(Component.literal("§cVanilla mob summoning is disabled! Only Sushi RPG custom mobs may be summoned."));

    @Inject(method = "createEntity", at = @At("HEAD"))
    private static void sushirpg$enforceCustomMobsOnly(CommandSourceStack source,
                                                       Holder.Reference<EntityType<?>> type,
                                                       Vec3 pos,
                                                       CompoundTag tag,
                                                       boolean initialize,
                                                       CallbackInfoReturnable<Entity> cir) throws CommandSyntaxException {
        if (!type.key().identifier().getNamespace().equals("sushirpg")) {
            throw ERROR_NOT_SUSHIRPG.create();
        }
    }
}
