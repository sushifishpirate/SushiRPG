package com.sushifishpirate.sushirpg.client.quest;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.client.intro.IntroManager;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.Optional;

/**
 * HUD Element that renders a dynamic navigation guide arrow at the top of the screen
 * pointing towards the village, plus the distance in meters (blocks).
 */
public class WaypointArrowHudElement implements HudElement {

    public static final net.minecraft.resources.Identifier WAYPOINT_TRACKER = Sushirpg.id("waypoint_tracker");

    public static void register() {
        HudElementRegistry.addLast(
                WAYPOINT_TRACKER,
                new WaypointArrowHudElement()
        );
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (IntroManager.isActive()) return;

        Optional<BlockPos> targetOpt = ClientWaypointManager.getTarget();
        if (targetOpt.isEmpty()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        BlockPos target = targetOpt.get();
        double dx = target.getX() + 0.5 - mc.player.getX();
        double dz = target.getZ() + 0.5 - mc.player.getZ();
        double distance2D = Math.sqrt(dx * dx + dz * dz);

        // Calculate relative angle to target (0 = straight ahead, +PI/2 = right, -PI/2 = left)
        double targetAngleRad = Math.atan2(dz, dx); // radians
        double playerYawRad = Math.toRadians(mc.player.getYRot() + 90.0F); // adjust standard yaw
        double diffRad = Mth.wrapDegrees(Math.toDegrees(targetAngleRad - playerYawRad));

        int screenW = graphics.guiWidth();
        int centerX = screenW / 2;
        int topY = 24;

        Font font = mc.font;
        int distInt = (int) Math.round(distance2D);
        String label = "Village: " + distInt + "m";

        // Draw HUD Compass Indicator
        graphics.pose().pushMatrix();
        graphics.pose().translate(centerX, topY);

        // Draw rotated arrow
        float rotationRad = (float) Math.toRadians(diffRad);
        graphics.pose().rotate(rotationRad);

        // Arrow shape using filled polygons / pixels
        // Emerald green arrow with dark border
        drawArrow(graphics);

        graphics.pose().popMatrix();

        // Distance text badge beneath arrow
        int textW = font.width(label);
        int badgeX = centerX - textW / 2 - 4;
        int badgeY = topY + 12;
        graphics.fill(badgeX, badgeY, badgeX + textW + 8, badgeY + 11, 0x90000000);
        graphics.fill(badgeX, badgeY + 10, badgeX + textW + 8, badgeY + 11, 0xFF34D399); // green underline
        graphics.centeredText(font, Component.literal("§a§l" + label), centerX, badgeY + 1, 0xFFFFFFFF);
    }

    private void drawArrow(GuiGraphicsExtractor graphics) {
        // Points upwards: (0, -7) is apex, (-5, 5) and (5, 5) are base wings
        // Background shadow / border
        graphics.fill(-1, -8, 2, -6, 0xFF0F172A);
        graphics.fill(-3, -6, 4, -4, 0xFF0F172A);
        graphics.fill(-5, -4, 6, -2, 0xFF0F172A);
        graphics.fill(-6, -2, 7, 0, 0xFF0F172A);
        graphics.fill(-6, 0, 7, 6, 0xFF0F172A);

        // Green arrow core
        graphics.fill(0, -7, 1, -5, 0xFF34D399);
        graphics.fill(-2, -5, 3, -3, 0xFF34D399);
        graphics.fill(-4, -3, 5, -1, 0xFF34D399);
        graphics.fill(-5, -1, 6, 1, 0xFF10B981);
        graphics.fill(-4, 1, 5, 4, 0xFF059669);
        // Center spine highlight
        graphics.fill(0, -6, 1, 3, 0xFFD1FAE5);
    }
}
