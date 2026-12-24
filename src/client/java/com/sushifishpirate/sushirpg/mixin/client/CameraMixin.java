package com.sushifishpirate.sushirpg.mixin.client;

import com.sushifishpirate.sushirpg.client.ability.ShadowburstCutsceneManager;
import com.sushifishpirate.sushirpg.client.dungeon.DungeonCutsceneManager;
import com.sushifishpirate.sushirpg.client.quest.MonsterCampCutsceneClient;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Shadow
    protected abstract void setPosition(double x, double y, double z);

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Inject(method = "isDetached()Z", at = @At("HEAD"), cancellable = true)
    private void sushirpg$detachDuringCutscene(CallbackInfoReturnable<Boolean> cir) {
        if (ShadowburstCutsceneManager.isActive() || DungeonCutsceneManager.isActive() || MonsterCampCutsceneClient.isActive()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "update(Lnet/minecraft/client/DeltaTracker;)V", at = @At("TAIL"))
    private void sushirpg$dungeonBossCutscene(DeltaTracker deltaTracker, CallbackInfo ci) {
        if (ShadowburstCutsceneManager.isActive()) {
            var player = Minecraft.getInstance().player;
            if (player != null) {
                float p = ShadowburstCutsceneManager.getProgress();
                double angle = p * Math.PI * 1.5; // Smooth 270-degree orbit around player
                double dist = 10.0; // 40% more zoomed out (was 7.15)
                double px = player.getX();
                double py = player.getY() + 1.2;
                double pz = player.getZ();

                double camX = px + Math.cos(angle) * dist;
                double camY = py + 3.2;
                double camZ = pz + Math.sin(angle) * dist;

                this.setPosition(camX, camY, camZ);

                double dx = px - camX;
                double dy = py - camY;
                double dz = pz - camZ;
                double horiz = Math.sqrt(dx * dx + dz * dz);
                float yaw = (float) (Math.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
                float pitch = (float) -(Math.atan2(dy, horiz) * (180.0 / Math.PI));
                this.setRotation(yaw, pitch);
            }
            return;
        }
        if (MonsterCampCutsceneClient.isActive()) {
            float p = MonsterCampCutsceneClient.getProgress();
            double camX, camY, camZ, targetX, targetY, targetZ;
            if (p < 0.55f) {
                float u = p / 0.55f;
                // Pan across the 5 goblins
                camX = 246.0 + u * 8.0;
                camY = 104.5 - u * 0.8;
                camZ = 82.0 - u * 18.0;
                targetX = 257.5 + u * 3.0;
                targetY = 101.2;
                targetZ = 70.5;
            } else {
                float u = (p - 0.55f) / 0.45f;
                // Glide in toward the waiting Goblin King at (278.5, 100, 66.5)
                camX = 254.0 + u * 16.0;
                camY = 103.7 - u * 1.2;
                camZ = 64.0 + u * 3.0;
                targetX = 278.5;
                targetY = 101.8;
                targetZ = 66.5;
            }
            this.setPosition(camX, camY, camZ);
            double dx = targetX - camX;
            double dy = targetY - camY;
            double dz = targetZ - camZ;
            double horiz = Math.sqrt(dx * dx + dz * dz);
            float yaw = (float) (Math.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
            float pitch = (float) -(Math.atan2(dy, horiz) * (180.0 / Math.PI));
            this.setRotation(yaw, pitch);
            return;
        }
        if (!DungeonCutsceneManager.isActive()) return;

        double bx = DungeonCutsceneManager.getBossX();
        double by = DungeonCutsceneManager.getBossY();
        double bz = DungeonCutsceneManager.getBossZ();

        // Smoothly orbit/pan in front of the boss pedestal
        double progress = 1.0 - (DungeonCutsceneManager.getTicksRemaining() / 70.0);
        double camX = bx + Math.sin(progress * Math.PI * 0.5) * 2.5 - 1.25;
        double camY = by + 1.8;
        double camZ = bz - 6.5 + progress * 1.2;

        this.setPosition(camX, camY, camZ);

        // Look directly at the boss
        double dx = bx - camX;
        double dy = (by + 0.5) - camY;
        double dz = bz - camZ;
        double horizDist = Math.sqrt(dx * dx + dz * dz);

        float yaw = (float) (Math.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
        float pitch = (float) -(Math.atan2(dy, horizDist) * (180.0 / Math.PI));

        this.setRotation(yaw, pitch);
    }
}
