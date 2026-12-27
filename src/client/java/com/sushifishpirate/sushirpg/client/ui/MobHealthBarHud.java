package com.sushifishpirate.sushirpg.client.ui;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.client.intro.IntroManager;
import com.sushifishpirate.sushirpg.entity.AdamNpcEntity;
import com.sushifishpirate.sushirpg.entity.CustomNpcEntity;
import com.sushifishpirate.sushirpg.entity.SebastianNpcEntity;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.EntityHitResult;

/**
 * Custom RPG-styled target mob health bar displayed at top-center when looking at a mob.
 * Matches SushiRPG's gold-and-obsidian HUD aesthetic with a trailing damage bar.
 */
public final class MobHealthBarHud {

    private static final int BAR_W = 156;
    private static final int BAR_H = 12;

    private static LivingEntity lastTarget = null;
    private static float displayedHp = 0.0F;
    private static long lastSeenMs = 0L;
    private static final long HIDE_DELAY_MS = 1800L;

    private MobHealthBarHud() {}

    public static void register() {
        HudElementRegistry.addLast(Sushirpg.id("mob_health_bar"), (graphics, deltaTracker) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null || IntroManager.isActive() || mc.debugEntries.isOverlayVisible()) {
                return;
            }

            long now = System.currentTimeMillis();
            if (mc.hitResult instanceof EntityHitResult ehr && ehr.getEntity() instanceof Mob mob) {
                if (!(mob instanceof AdamNpcEntity) && !(mob instanceof SebastianNpcEntity) && !(mob instanceof CustomNpcEntity) && mob.isAlive()) {
                    if (lastTarget != mob) {
                        lastTarget = mob;
                        displayedHp = mob.getHealth();
                    }
                    lastSeenMs = now;
                }
            }

            if (lastTarget == null || !lastTarget.isAlive() || (now - lastSeenMs) > HIDE_DELAY_MS) {
                lastTarget = null;
                return;
            }

            float maxHp = Math.max(1.0F, lastTarget.getMaxHealth());
            float hp = Math.max(0.0F, Math.min(maxHp, lastTarget.getHealth()));

            // Smooth trailing golden damage bar
            float dt = Math.min(0.1F, deltaTracker.getRealtimeDeltaTicks() / 20.0F);
            if (displayedHp > hp) {
                displayedHp = Math.max(hp, displayedHp - (maxHp * 0.45F * dt));
            } else {
                displayedHp = hp;
            }

            // Render crisp RPG health bar floating ABOVE the mob's head in screen space
            var cam = mc.gameRenderer.mainCamera();
            var camPos = cam.position();
            double wx = lastTarget.getX() - camPos.x;
            double wy = (lastTarget.getY() + lastTarget.getBbHeight() + 0.55) - camPos.y;
            double wz = lastTarget.getZ() - camPos.z;

            org.joml.Matrix4f viewRot = cam.getViewRotationMatrix(new org.joml.Matrix4f());
            org.joml.Vector4f viewPos = new org.joml.Vector4f((float) wx, (float) wy, (float) wz, 1.0F);
            viewRot.transform(viewPos);
            if (viewPos.z >= -0.2F) {
                return; // Behind camera
            }

            double fovDeg = mc.options.fov().get();
            float aspect = (float) graphics.guiWidth() / (float) Math.max(1, graphics.guiHeight());
            float tanHalfFov = (float) Math.tan(Math.toRadians(fovDeg * 0.5));
            float ndcX = viewPos.x / (-viewPos.z * tanHalfFov * aspect);
            float ndcY = viewPos.y / (-viewPos.z * tanHalfFov);
            if (ndcX < -1.1F || ndcX > 1.1F || ndcY < -1.1F || ndcY > 1.1F) {
                return;
            }

            int sx = Math.round((ndcX * 0.5F + 0.5F) * graphics.guiWidth());
            int sy = Math.round((0.5F - ndcY * 0.5F) * graphics.guiHeight());
            renderAt(graphics, mc.font, sx, sy, lastTarget.getName().getString(), hp, displayedHp, maxHp);
        });
    }

    private static void renderAt(GuiGraphicsExtractor g, Font font, int cx, int cy, String name, float hp, float trailHp, float maxHp) {
        int barW = 76;
        int barH = 8;
        int x0 = cx - barW / 2;
        int y0 = cy - barH / 2;
        int x1 = x0 + barW;
        int y1 = y0 + barH;

        // Mob name centered above bar
        int nameW = font.width(name);
        g.text(font, name, cx - nameW / 2, y0 - 10, 0xFFFFE599, true);

        // Outer dark shadow + gold frame border
        g.fill(x0 - 2, y0 - 2, x1 + 2, y1 + 2, 0xCC0D0A07);
        g.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFFD4A23A);

        // Inner dark background
        g.fill(x0, y0, x1, y1, 0xFF1A1210);

        // Trailing golden damage bar
        int trailW = Math.round((trailHp / maxHp) * barW);
        if (trailW > 0) {
            g.fill(x0, y0, x0 + trailW, y1, 0xFFE8BE55);
        }

        // Main crimson health fill
        int fillW = Math.round((hp / maxHp) * barW);
        if (fillW > 0) {
            g.fill(x0, y0, x0 + fillW, y1, 0xFFB82020);
            g.fill(x0, y0, x0 + fillW, y0 + barH / 2, 0xFFE03C34);
            g.fill(x0, y0, x0 + fillW, y0 + 1, 0xFFFF7A6E);
        }

        // HP / MAX text centered inside the bar (compact)
        String hpText = String.format("%d/%d", (int) Math.ceil(hp), (int) Math.ceil(maxHp));
        int textW = font.width(hpText);
        g.text(font, hpText, cx - textW / 2, y0, 0xFFFFFFFF, true);
    }
}
