package com.sushifishpirate.sushirpg.mixin.client;

import com.sushifishpirate.sushirpg.client.tooltip.RpgTooltipEnhancer;
import com.sushifishpirate.sushirpg.item.RpgItemRarity;
import com.sushifishpirate.sushirpg.item.RpgItemRarityRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces vanilla's default purple tooltip background with a sleek dark RPG slate background
 * and rarity-colored 1px outer border.
 */
@Mixin(TooltipRenderUtil.class)
public class TooltipRenderUtilMixin {

    @Inject(method = "extractTooltipBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIILnet/minecraft/resources/Identifier;)V",
            at = @At("HEAD"), cancellable = true)
    private static void sushirpg$customTooltipBackground(GuiGraphicsExtractor extractor, int x, int y, int width, int height, Identifier background, CallbackInfo ci) {
        ItemStack stack = RpgTooltipEnhancer.currentHoveredStack;
        if (stack == null || stack.isEmpty()) return;

        RpgItemRarity rarity = RpgItemRarityRegistry.getRarity(stack);
        int borderCol = rarity.color();

        int x1 = x - 4;
        int y1 = y - 4;
        int x2 = x + width + 4;
        int y2 = y + height + 4;

        // Dark fantasy textured background (95% opaque rich dark slate #0E0F14)
        extractor.fill(x1, y1, x2, y2, 0xF60E0F14);

        // Subtle dark vignette bevel
        extractor.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, 0x2A000000);

        // 1px solid outer rarity border
        extractor.fill(x1, y1, x2, y1 + 1, borderCol);
        extractor.fill(x1, y2 - 1, x2, y2, borderCol);
        extractor.fill(x1, y1 + 1, x1 + 1, y2 - 1, borderCol);
        extractor.fill(x2 - 1, y1 + 1, x2, y2 - 1, borderCol);

        ci.cancel();
    }
}
