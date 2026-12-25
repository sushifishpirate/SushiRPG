package com.sushifishpirate.sushirpg.mixin.client;

import com.sushifishpirate.sushirpg.client.ability.ShadowburstCutsceneManager;
import com.sushifishpirate.sushirpg.client.dungeon.DungeonCutsceneManager;
import com.sushifishpirate.sushirpg.client.quest.MonsterCampCutsceneClient;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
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

    @Shadow
    public abstract Vec3 position();

    @Shadow
    public abstract Matrix4f getViewRotationMatrix(Matrix4f dest);

    @Shadow
    private Matrix4f createProjectionMatrixForCulling() {
        throw new AssertionError();
    }

    @Shadow
    private void prepareCullFrustum(Matrix4fc modelView, Matrix4f projection, Vec3 cameraPos) {}

    private void sushirpg$rebuildFrustum() {
        Matrix4f viewRot = this.getViewRotationMatrix(new Matrix4f());
        Matrix4f proj = this.createProjectionMatrixForCulling();
        this.prepareCullFrustum(viewRot, proj, this.position());
    }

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
                this.sushirpg$rebuildFrustum();
            }
            return;
        }
        if (MonsterCampCutsceneClient.isActive()) {
            float p = MonsterCampCutsceneClient.getProgress();
            double camX, camY, camZ, targetX, targetY, targetZ;
            if (p < 0.56f) {
                // Shot 1: Smooth pan over the 5 normal goblins
                float u = p / 0.56f;
                camX = 247.0 + u * 6.0;
                camY = 104.2 - u * 0.4;
                camZ = 82.5 - u * 21.0;
                targetX = 258.0 + u * 2.5;
                targetY = 101.2;
                targetZ = 71.0 - u * 2.5;
            } else {
                // Shot 2: Hard CUT to low-angle pan UP to the Goblin King at (278.5, 100, 72.5)
                float u = (p - 0.56f) / 0.44f;
                camX = 270.0 + u * 2.5;
                camY = 100.8 + u * 2.6;
                camZ = 75.5 - u * 1.5;
                targetX = 278.5;
                targetY = 100.8 + u * 1.6;
                targetZ = 72.5;
            }
            this.setPosition(camX, camY, camZ);
            double dx = targetX - camX;
            double dy = targetY - camY;
            double dz = targetZ - camZ;
            double horiz = Math.sqrt(dx * dx + dz * dz);
            float yaw = (float) (Math.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
            float pitch = (float) -(Math.atan2(dy, horiz) * (180.0 / Math.PI));
            this.setRotation(yaw, pitch);
            this.sushirpg$rebuildFrustum();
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
        this.sushirpg$rebuildFrustum();
    }
}
