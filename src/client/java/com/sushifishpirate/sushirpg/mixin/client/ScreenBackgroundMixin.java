package com.sushifishpirate.sushirpg.mixin.client;

import com.sushifishpirate.sushirpg.client.gui.RpgMenuAtmosphere;
import com.sushifishpirate.sushirpg.client.gui.screens.RpgPauseScreen;
import com.sushifishpirate.sushirpg.client.gui.screens.RpgTitleScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin to render the cohesive Japanese fantasy atmosphere across all screens
 * (Singleplayer / SelectWorldScreen, Multiplayer / JoinMultiplayerScreen, Options, etc.)
 * replacing vanilla's blurry dirt backgrounds.
 */
@Mixin(Screen.class)
public abstract class ScreenBackgroundMixin {

    @Shadow @Final protected Minecraft minecraft;
    @Shadow public int width;
    @Shadow public int height;
    @Shadow public abstract boolean isInGameUi();
    @Shadow protected abstract void extractMenuBackground(GuiGraphicsExtractor graphics);

    @Inject(method = "extractBackground", at = @At("HEAD"), cancellable = true)
    private void sushirpg$customScreenBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (this.isInGameUi()) {
            return;
        }
        Screen self = (Screen) (Object) this;
        if (self instanceof RpgTitleScreen || self instanceof RpgPauseScreen) {
            return;
        }

        if (this.minecraft.level == null) {
            // Out-of-world screens: Singleplayer, Multiplayer, Options, Language, etc.
            // 1. Draw Title Screen scenic Japanese panorama
            graphics.blit(RpgMenuAtmosphere.BG_PANORAMA, 0, 0, this.width, this.height, 0.0f, 1.0f, 0.0f, 1.0f);

            // 2. Ambient Floating Sakura Petals & Embers
            RpgMenuAtmosphere.drawAtmosphere(graphics, this.width, this.height, partialTick);

            // 3. Soft twilight vignette wash for contrast and readability
            graphics.fill(0, 0, this.width, this.height, 0x88060914);

            // 4. Draw menu background headers/footers
            this.extractMenuBackground(graphics);

            ci.cancel();
        } else {
            // In-world submenus (Options, Video Settings opened during gameplay)
            graphics.fill(0, 0, this.width, this.height, 0x90060914);
            RpgMenuAtmosphere.drawAtmosphere(graphics, this.width, this.height, partialTick);
            this.extractMenuBackground(graphics);
            ci.cancel();
        }
    }

    @Inject(method = "shouldCloseOnEsc", at = @At("HEAD"), cancellable = true)
    private void sushirpg$preventEscInForgeShop(CallbackInfoReturnable<Boolean> cir) {
        Screen self = (Screen) (Object) this;
        if (self.getTitle() != null && self.getTitle().getString().contains("Seb's Forge Shop")) {
            cir.setReturnValue(false);
        }
    }
}
