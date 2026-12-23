package com.sushifishpirate.sushirpg.mixin.client;

import com.sushifishpirate.sushirpg.client.gui.WildfireBossBarRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.network.chat.Component;
import net.minecraft.world.BossEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossHealthOverlay.class)
public class BossHealthOverlayMixin {

    @Inject(
            method = "extractBar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/world/BossEvent;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void sushirpg$renderCustomWildfireBar(GuiGraphicsExtractor graphics, int x, int y, BossEvent event, CallbackInfo ci) {
        if (WildfireBossBarRenderer.isWildfireBoss(event)) {
            WildfireBossBarRenderer.render(graphics, graphics.guiWidth() / 2, Math.max(2, y - 8), event);
            ci.cancel();
        }
    }

    @Redirect(
            method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V"
            )
    )
    private void sushirpg$skipWildfireVanillaText(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y, int color) {
        String str = text.getString();
        if (str.contains("Wildfire") || str.contains("Infernal Sovereign")) {
            return;
        }
        graphics.text(font, text, x, y, color);
    }
}
