package com.sushifishpirate.sushirpg.mixin;

import com.sushifishpirate.sushirpg.item.ClassItemCategory;
import com.sushifishpirate.sushirpg.item.ClassItemRegistry;
import com.sushifishpirate.sushirpg.rpgclass.PlayerClassData;
import com.sushifishpirate.sushirpg.rpgclass.RpgClass;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.ArmorSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin into {@link ArmorSlot#mayPlace(ItemStack)} to block class-locked armor
 * from being placed into armor slots by drag-and-drop or shift-click.
 * <p>
 * {@code moveItemStackTo()} in {@code AbstractContainerMenu} calls
 * {@code slot.mayPlace(stack)} before inserting, so returning false here
 * cleanly blocks both manual dragging AND shift-clicking into armor slots.
 */
@Mixin(ArmorSlot.class)
public abstract class ArmorSlotMixin {

    @Shadow @Final private LivingEntity owner;

    @Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
    private void sushirpg$blockClassLockedArmor(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!(owner instanceof ServerPlayer sp)) return;
        if (stack.isEmpty()) return;

        ClassItemCategory cat = ClassItemRegistry.getCategory(stack);
        if (!cat.isClassLocked()) return;

        RpgClass playerClass = PlayerClassData.getPlayerClass(sp);
        if (ClassItemRegistry.canClassUse(playerClass, stack)) return;

        // Blocked! Send actionbar feedback and prevent placement.
        String required = ClassItemRegistry.requiredClassName(stack);
        String catDisplay = cat.displayName();
        sp.sendSystemMessage(
                Component.literal("§c§lOnly " + required + "s §ccan equip §e" + catDisplay + " §cgear!"),
                true
        );
        cir.setReturnValue(false);
    }
}
