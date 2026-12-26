package com.sushifishpirate.sushirpg.client.ui;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.client.intro.IntroManager;
import com.sushifishpirate.sushirpg.entity.AdamNpcEntity;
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
                if (!(mob instanceof AdamNpcEntity) && !(mob instanceof SebastianNpcEntity) && mob.isAlive()) {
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

            render(graphics, mc.font, lastTarget.getName().getString(), hp, displayedHp, maxHp);
        });
    }

    private static void render(GuiGraphicsExtractor g, Font font, String name, float hp, float trailHp, float maxHp) {
        int cx = g.guiWidth() / 2;
        int x0 = cx - BAR_W / 2;
        int y0 = 26;
        int x1 = x0 + BAR_W;
        int y1 = y0 + BAR_H;

        // Mob name centered above bar with drop shadow
        int nameW = font.width(name);
        g.text(font, name, cx - nameW / 2, y0 - 11, 0xFFFFE599, true);

        // Outer dark drop shadow
        g.fill(x0 - 2, y0 - 2, x1 + 2, y1 + 2, 0xCC0D0A07);

        // Ornate gold frame border (matches SushiRPG Quest/Level HUD)
        g.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFFD4A23A);
        g.fill(x0 - 2, y0 - 2, x0, y0, 0xFFFFDC73); // corner rivets
        g.fill(x1, y0 - 2, x1 + 2, y0, 0xFFFFDC73);
        g.fill(x0 - 2, y1, x0, y1 + 2, 0xFFFFDC73);
        g.fill(x1, y1, x1 + 2, y1 + 2, 0xFFFFDC73);

        // Inner dark background
        g.fill(x0, y0, x1, y1, 0xFF1A1210);

        // Trailing golden damage bar
        int trailW = Math.round((trailHp / maxHp) * BAR_W);
        if (trailW > 0) {
            g.fill(x0, y0, x0 + trailW, y1, 0xFFE8BE55);
        }

        // Main crimson health fill with glossy top highlight
        int fillW = Math.round((hp / maxHp) * BAR_W);
        if (fillW > 0) {
            g.fill(x0, y0, x0 + fillW, y1, 0xFFB82020);
            g.fill(x0, y0, x0 + fillW, y0 + BAR_H / 2, 0xFFE03C34);
            g.fill(x0, y0, x0 + fillW, y0 + 1, 0xFFFF7A6E);
        }

        // HP / MAX text centered inside the bar
        String hpText = String.format("%d / %d", (int) Math.ceil(hp), (int) Math.ceil(maxHp));
        int textW = font.width(hpText);
        g.text(font, hpText, cx - textW / 2, y0 + 2, 0xFFFFFFFF, true);
    }
}
