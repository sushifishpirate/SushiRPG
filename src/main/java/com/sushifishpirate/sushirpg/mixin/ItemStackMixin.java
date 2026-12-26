package com.sushifishpirate.sushirpg.mixin;

import com.sushifishpirate.sushirpg.item.RpgItemCategory;
import com.sushifishpirate.sushirpg.item.RpgItemRarityRegistry;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Makes all armor and weapons effectively unbreakable (never lose durability)
 * without adding the UNBREAKABLE component, so the "Unbreakable" tooltip flag never shows.
 */
@Mixin(ItemStack.class)
public class ItemStackMixin {

    @Inject(method = "setDamageValue(I)V", at = @At("HEAD"), cancellable = true)
    private void sushirpg$preventArmorAndWeaponDamage(int damage, CallbackInfo ci) {
        if (damage <= 0) return;
        ItemStack self = (ItemStack) (Object) this;
        RpgItemCategory cat = RpgItemRarityRegistry.getCategory(self);
        if (cat == RpgItemCategory.ARMOR || cat == RpgItemCategory.WEAPON) {
            ci.cancel();
        }
    }
}
