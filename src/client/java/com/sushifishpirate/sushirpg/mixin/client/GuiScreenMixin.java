package com.sushifishpirate.sushirpg.mixin.client;

import com.sushifishpirate.sushirpg.client.gui.screens.RpgPauseScreen;
import com.sushifishpirate.sushirpg.client.gui.screens.RpgTitleScreen;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Mixin into {@link Gui#setScreen(Screen)} to transparently replace vanilla
 * TitleScreen and PauseScreen with SushiRPG custom screens.
 */
@Mixin(Gui.class)
public class GuiScreenMixin {

    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen sushirpg$replaceScreen(Screen screen) {
        if (screen != null) {
            // Replace vanilla TitleScreen with custom RPG Title Screen
            if (screen.getClass() == TitleScreen.class) {
                return new RpgTitleScreen();
            }
            // Replace vanilla PauseScreen with custom RPG Pause Screen
            if (screen.getClass() == PauseScreen.class) {
                return new RpgPauseScreen(((PauseScreen) screen).showsPauseMenu());
            }
        }
        return screen;
    }
}
