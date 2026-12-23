package com.sushifishpirate.sushirpg.mixin.client;

import com.sushifishpirate.sushirpg.client.gui.TitleMusicPlayerOverlay;
import com.sushifishpirate.sushirpg.client.gui.screens.RpgTitleScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class TitleMusicScreenMixin {

    @Shadow protected Minecraft minecraft;
    @Shadow public int width;
    @Shadow public int height;

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void sushirpg$renderTitleMusicPlayer(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        Screen self = (Screen) (Object) this;
        if (this.minecraft != null && this.minecraft.level == null && (self instanceof RpgTitleScreen || self instanceof TitleScreen)) {
            TitleMusicPlayerOverlay.render(graphics, this.width, this.height, mouseX, mouseY);
        }
    }
}
