package com.sushifishpirate.sushirpg.mixin.client;

import com.sushifishpirate.sushirpg.world.BiomeSetterManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugEntryBiome;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugEntryBiome.class)
public class DebugEntryBiomeMixin {

    @Inject(
        method = "display(Lnet/minecraft/client/gui/components/debug/DebugScreenDisplayer;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/chunk/LevelChunk;Lnet/minecraft/world/level/chunk/LevelChunk;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void sushirpg$showCustomBiomeAreaName(
            DebugScreenDisplayer displayer,
            Level level,
            LevelChunk clientChunk,
            LevelChunk serverChunk,
            CallbackInfo ci
    ) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        BlockPos pos = player.blockPosition();
        String customName = BiomeSetterManager.getAreaNameAt(pos.getX(), pos.getY(), pos.getZ());
        if (customName != null) {
            displayer.addLine("Biome: " + customName);
            ci.cancel();
        }
    }
}
