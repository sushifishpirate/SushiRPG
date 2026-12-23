package com.sushifishpirate.sushirpg.mixin.client;

import com.sushifishpirate.sushirpg.client.item.ItemEntityRarityAccessor;
import com.sushifishpirate.sushirpg.item.RpgItemRarity;
import com.sushifishpirate.sushirpg.item.RpgItemRarityRegistry;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies rarity-colored outline glow to dropped items (matching entity outline shader),
 * with NO beacon beams, NO particles, and NO ground light disks.
 */
@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V",
            at = @At("TAIL"))
    private void sushirpg$extractRarity(ItemEntity entity, ItemEntityRenderState state, float partialTick, CallbackInfo ci) {
        ItemStack stack = entity.getItem();
        RpgItemRarity rarity = RpgItemRarityRegistry.getRarity(stack);
        ItemEntityRarityAccessor accessor = (ItemEntityRarityAccessor) state;
        accessor.sushirpg$setRarity(rarity);
        accessor.sushirpg$setGameTime(entity.tickCount + partialTick);

        if (rarity != null) {
            // Apply Minecraft entity glowing outline in the item's exact rarity color
            state.outlineColor = ARGB.opaque(rarity.color());
        }
    }
}
