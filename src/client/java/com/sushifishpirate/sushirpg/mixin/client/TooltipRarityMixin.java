package com.sushifishpirate.sushirpg.mixin.client;

import com.sushifishpirate.sushirpg.client.tooltip.RpgTooltipEnhancer;
import com.sushifishpirate.sushirpg.item.RpgItemCategory;
import com.sushifishpirate.sushirpg.item.RpgItemRarity;
import com.sushifishpirate.sushirpg.item.RpgItemRarityRegistry;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2ic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin into GuiGraphicsExtractor to draw:
 * - Glowing title separator bar under item name
 * - Ornate textured corner brackets matching rarity
 * - Textured Roman numeral pill badges for enchantments
 * - Textured Rarity & Category badges at bottom of tooltip (NO PLAIN TEXT!)
 */
@Mixin(GuiGraphicsExtractor.class)
public abstract class TooltipRarityMixin {

    @Shadow public abstract int guiWidth();
    @Shadow public abstract int guiHeight();
    @Shadow public abstract Matrix3x2fStack pose();
    @Shadow public abstract void fill(int x1, int y1, int x2, int y2, int color);
    // Note: parameters in GuiGraphicsExtractor are (Identifier location, int x0, int y0, int x1, int y1, float u0, float u1, float v0, float v1)
    @Shadow public abstract void blit(Identifier location, int x0, int y0, int x1, int y1, float u0, float u1, float v0, float v1);

    @Unique
    private static final ThreadLocal<ItemStack> sushirpg$currentTooltipStack = new ThreadLocal<>();

    @Unique
    private void drawSprite(Identifier texture, int x, int y, int width, int height, float u0, float u1, float v0, float v1) {
        blit(texture, x, y, x + width, y + height, u0, u1, v0, v1);
    }

    @Unique
    private void drawSprite(Identifier texture, int x, int y, int width, int height) {
        drawSprite(texture, x, y, width, height, 0.0f, 1.0f, 0.0f, 1.0f);
    }

    @Inject(method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V",
            at = @At("HEAD"))
    private void sushirpg$captureTooltipStack(Font font, ItemStack stack, int mouseX, int mouseY, CallbackInfo ci) {
        sushirpg$currentTooltipStack.set(stack);
    }

    @Inject(method = "tooltip", at = @At("TAIL"))
    private void sushirpg$drawTexturedDecorations(Font font, List<ClientTooltipComponent> components,
                                                  int mouseX, int mouseY,
                                                  ClientTooltipPositioner positioner,
                                                  Identifier background, boolean hasFirstLineExtra,
                                                  CallbackInfo ci) {
        ItemStack stack = sushirpg$currentTooltipStack.get();
        if (stack == null || stack.isEmpty()) {
            stack = RpgTooltipEnhancer.currentHoveredStack;
        }
        if (stack == null || stack.isEmpty()) return;

        RpgItemRarity rarity = RpgItemRarityRegistry.getRarity(stack);
        RpgItemCategory category = RpgItemRarityRegistry.getCategory(stack);
        String rarityName = rarity.name().toLowerCase();
        String categoryName = category.name().toLowerCase();

        // Calculate tooltip dimensions
        int tooltipWidth = 0;
        int firstLineExtra = (hasFirstLineExtra && components.size() > 1) ? 0 : -2;
        int tooltipHeight = firstLineExtra;
        for (ClientTooltipComponent comp : components) {
            int w = comp.getWidth(font);
            if (w > tooltipWidth) tooltipWidth = w;
            tooltipHeight += comp.getHeight(font);
        }

        Vector2ic pos = positioner.positionTooltip(guiWidth(), guiHeight(), mouseX, mouseY, tooltipWidth, tooltipHeight);
        int x = pos.x();
        int y = pos.y();
        int w = tooltipWidth;
        int h = tooltipHeight;

        // ─── 1. ORNATE TEXTURED CORNER BRACKETS ──────────────────────────────
        Identifier cornerId = Identifier.fromNamespaceAndPath("sushirpg", "textures/gui/tooltip/frames/corner_" + rarityName + ".png");
        int cw = 8;
        int ch = 8;
        // Top-left
        drawSprite(cornerId, x - 5, y - 5, cw, ch, 0.0f, 1.0f, 0.0f, 1.0f);
        // Top-right (flipped horizontal)
        drawSprite(cornerId, x + w + 5 - cw, y - 5, cw, ch, 1.0f, 0.0f, 0.0f, 1.0f);
        // Bottom-left (flipped vertical)
        drawSprite(cornerId, x - 5, y + h + 5 - ch, cw, ch, 0.0f, 1.0f, 1.0f, 0.0f);
        // Bottom-right (flipped both)
        drawSprite(cornerId, x + w + 5 - cw, y + h + 5 - ch, cw, ch, 1.0f, 0.0f, 1.0f, 0.0f);

        // ─── 2. GLOWING TITLE SEPARATOR ──────────────────────────────────────
        if (components.size() > 1) {
            int firstLineH = components.get(0).getHeight(font);
            int sepY = y + firstLineH + 2;
            Identifier sepId = Identifier.fromNamespaceAndPath("sushirpg", "textures/gui/tooltip/frames/separator_" + rarityName + ".png");
            drawSprite(sepId, x - 2, sepY, w + 4, 3);
        }

        // ─── 3. TEXTURED ENCHANTMENT ROMAN NUMERAL BADGES ────────────────────
        int curY = y;
        for (int i = 0; i < components.size(); i++) {
            ClientTooltipComponent comp = components.get(i);
            Integer level = RpgTooltipEnhancer.currentLineEnchants.get(i);
            if (level != null && level >= 1 && level <= 10) {
                String badgeColor = level <= 2 ? "green" : (level <= 4 ? "blue" : "red");
                Identifier numId = Identifier.fromNamespaceAndPath("sushirpg", "textures/gui/tooltip/badges/numeral_" + level + "_" + badgeColor + ".png");
                int numW = RpgTooltipEnhancer.getNumeralBadgeWidth(level);
                int numH = 10;
                int numX = x + w - numW;
                int numY = curY;
                drawSprite(numId, numX, numY, numW, numH);
            }
            curY += comp.getHeight(font);
        }

        // ─── 4. BOTTOM TEXTURED BADGES (RARITY + CATEGORY) ───────────────────
        int rarityW = RpgTooltipEnhancer.getRarityBadgeWidth(rarity);
        int categoryW = RpgTooltipEnhancer.getCategoryBadgeWidth(category);
        int badgeH = 11;
        int badgeY = y + h - badgeH - 1;
        int badgeX = x;

        Identifier rarityBadgeId = Identifier.fromNamespaceAndPath("sushirpg", "textures/gui/tooltip/badges/rarity_" + rarityName + ".png");
        Identifier categoryBadgeId = Identifier.fromNamespaceAndPath("sushirpg", "textures/gui/tooltip/badges/category_" + categoryName + ".png");

        drawSprite(rarityBadgeId, badgeX, badgeY, rarityW, badgeH);
        drawSprite(categoryBadgeId, badgeX + rarityW + 4, badgeY, categoryW, badgeH);

        // Clean up
        sushirpg$currentTooltipStack.remove();
        RpgTooltipEnhancer.currentHoveredStack = ItemStack.EMPTY;
        RpgTooltipEnhancer.currentLineEnchants.clear();
    }
}
