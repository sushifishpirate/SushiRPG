package com.sushifishpirate.sushirpg.client.stats;

import com.mojang.blaze3d.platform.InputConstants;
import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.client.gui.RpgMenuAtmosphere;
import com.sushifishpirate.sushirpg.client.level.ClientLevelManager;
import com.sushifishpirate.sushirpg.stats.PlayerStatsData.StatType;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

/**
 * AAA Japanese Fantasy Shrine Temple Stats Screen for SushiRPG.
 *
 * Visual Features:
 * - Authentic Japanese Shrine Pagoda Header & Golden Torii Trims
 * - Deep Crimson Lacquer & Obsidian Tablet with Gold Filigree borders
 * - Real-time ambient Sakura Petals & Embers drifting in the background
 * - 64x64 HD Stat Badges (Magatama Heart, Flaming Katana, Hawk Target, Arcane Orb, etc.)
 * - 2-Column sleek Lacquer Stat Trays with hover glows
 * - Glowing [+]-Buttons with normal, hover, and disabled textures
 * - Real-time stat point spending with reliable direct mouse coordinate detection
 */
public class StatsScreen extends Screen {

    // Textures
    private static final Identifier SHRINE_ROOF = Sushirpg.id("textures/gui/pause/shrine_header_roof.png");
    private static final Identifier SHRINE_SIDE_FLAG = Sushirpg.id("textures/gui/pause/shrine_side_flag.png");
    private static final Identifier BTN_PLUS_NORM = Sushirpg.id("textures/gui/stats/btn_plus_norm.png");
    private static final Identifier BTN_PLUS_HOVER = Sushirpg.id("textures/gui/stats/btn_plus_hover.png");
    private static final Identifier BTN_PLUS_DISABLED = Sushirpg.id("textures/gui/stats/btn_plus_disabled.png");
    private static final Identifier SLOT_BG = Sushirpg.id("textures/gui/stats/stat_slot_bg.png");
    private static final Identifier SLOT_BG_HOVER = Sushirpg.id("textures/gui/stats/stat_slot_bg_hover.png");

    // Stat Icons
    private static final Identifier ICON_HEALTH = Sushirpg.id("textures/gui/stats/stat_health.png");
    private static final Identifier ICON_STRENGTH = Sushirpg.id("textures/gui/stats/stat_strength.png");
    private static final Identifier ICON_CRIT_DMG = Sushirpg.id("textures/gui/stats/stat_crit_damage.png");
    private static final Identifier ICON_CRIT_CHANCE = Sushirpg.id("textures/gui/stats/stat_crit_chance.png");
    private static final Identifier ICON_EVASION = Sushirpg.id("textures/gui/stats/stat_evasion.png");
    private static final Identifier ICON_INTELLIGENCE = Sushirpg.id("textures/gui/stats/stat_intelligence.png");
    private static final Identifier ICON_DEFENCE = Sushirpg.id("textures/gui/stats/stat_defence.png");

    private static final int TABLET_W = 390;
    private static final int TABLET_H = 225;

    // Stat slot definition
    private record StatSlot(StatType type, String name, Identifier icon, String desc, int col, int row) {}
    private final List<StatSlot> slots = new ArrayList<>();

    // Per-button geometry for precise clicking
    private static final class ButtonBounds {
        int x, y, w, h;
    }
    private final ButtonBounds[] plusButtons = new ButtonBounds[7];

    private int hoveredSlot = -1;
    private int hoveredPlus = -1;
    private int tickCount = 0;

    public StatsScreen() {
        super(Component.literal("Character Attributes"));

        for (int i = 0; i < 7; i++) {
            plusButtons[i] = new ButtonBounds();
        }

        // Column 0 (Left Column - 4 stats)
        slots.add(new StatSlot(StatType.HEALTH, "Health", ICON_HEALTH, "Increases maximum hit points (+2 HP per point).", 0, 0));
        slots.add(new StatSlot(StatType.STRENGTH, "Strength", ICON_STRENGTH, "Increases physical weapon attack damage (+1 ATK per point).", 0, 1));
        slots.add(new StatSlot(StatType.DEFENCE, "Defence", ICON_DEFENCE, "Grants damage reduction against incoming physical attacks.", 0, 2));
        slots.add(new StatSlot(StatType.INTELLIGENCE, "Intelligence", ICON_INTELLIGENCE, "Boosts spell power, mana capacity and mana abilities.", 0, 3));

        // Column 1 (Right Column - 3 stats)
        slots.add(new StatSlot(StatType.CRIT_CHANCE, "Crit Chance", ICON_CRIT_CHANCE, "Increases chance to land a critical strike (+1% per point).", 1, 0));
        slots.add(new StatSlot(StatType.CRIT_DAMAGE, "Crit Damage", ICON_CRIT_DMG, "Multiplier for critical strike damage (+0.05x per point).", 1, 1));
        slots.add(new StatSlot(StatType.EVASION, "Evasion", ICON_EVASION, "Chance to completely dodge an enemy's strike (+1% per point).", 1, 2));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        tickCount++;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int screenWidth = graphics.guiWidth();
        int screenHeight = graphics.guiHeight();

        // 1. Dark atmospheric backdrop + Sakura Petals & Embers
        graphics.fill(0, 0, screenWidth, screenHeight, 0x99000000);
        RpgMenuAtmosphere.drawAtmosphere(graphics, screenWidth, screenHeight, delta);

        int tabletX = (screenWidth - TABLET_W) / 2;
        int tabletY = (screenHeight - TABLET_H) / 2 + 10;

        // 2. Hanging Red Swallowtail Shrine Flags on left & right flanks
        int flagW = 20;
        int flagH = 46;
        graphics.blit(SHRINE_SIDE_FLAG, tabletX - flagW - 3, tabletY + 28, tabletX - 3, tabletY + 28 + flagH, 0.0f, 1.0f, 0.0f, 1.0f);
        graphics.blit(SHRINE_SIDE_FLAG, tabletX + TABLET_W + 3, tabletY + 28, tabletX + TABLET_W + flagW + 3, tabletY + 28 + flagH, 1.0f, 0.0f, 0.0f, 1.0f);

        // 3. Ornate Japanese Shrine Pagoda Roof on top
        int roofW = 340;
        int roofH = 26;
        int roofX = tabletX + (TABLET_W - roofW) / 2;
        int roofY = tabletY - 22;
        graphics.blit(SHRINE_ROOF, roofX, roofY, roofX + roofW, roofY + roofH, 0.0f, 1.0f, 0.0f, 1.0f);

        // 4. Main Shrine Tablet Base (Crimson Lacquer & Obsidian)
        // Outer dark drop shadow
        graphics.fill(tabletX - 4, tabletY - 4, tabletX + TABLET_W + 4, tabletY + TABLET_H + 4, 0xBB000000);
        // Golden filigree rim
        graphics.fill(tabletX - 2, tabletY - 2, tabletX + TABLET_W + 2, tabletY + TABLET_H + 2, 0xFFC5A059);
        // Deep crimson border
        graphics.fill(tabletX - 1, tabletY - 1, tabletX + TABLET_W + 1, tabletY + TABLET_H + 1, 0xFF8A141E);
        // Obsidian inner stone background
        graphics.fill(tabletX, tabletY, tabletX + TABLET_W, tabletY + TABLET_H, 0xF5100B14);

        // Subtle diagonal crimson pinstripes
        for (int py = tabletY; py < tabletY + TABLET_H; py += 12) {
            graphics.fill(tabletX + 2, py, tabletX + TABLET_W - 2, py + 1, 0x1A8A141E);
        }

        // 5. Header Banner Placard
        int headerBoxH = 32;
        graphics.fill(tabletX + 4, tabletY + 4, tabletX + TABLET_W - 4, tabletY + headerBoxH, 0xEE1E0E18);
        graphics.fill(tabletX + 4, tabletY + headerBoxH - 1, tabletX + TABLET_W - 4, tabletY + headerBoxH, 0xFF8A141E);
        graphics.fill(tabletX + 4, tabletY + headerBoxH, tabletX + TABLET_W - 4, tabletY + headerBoxH + 1, 0xFFC5A059);

        Font font = this.font;
        int availablePts = ClientStatsManager.getAvailablePoints();
        int playerLvl = ClientLevelManager.level();

        // Header Titles
        String titleText = "◆  CHARACTER STATS  ◆";
        graphics.centeredText(font, titleText, tabletX + TABLET_W / 2, tabletY + 7, 0xFFFFD700);

        String levelText = "Level " + playerLvl + " Adventurer";
        graphics.text(font, levelText, tabletX + 16, tabletY + 18, 0xFFE0D0B0, true);

        // Available Points Pill Badge on Right
        int ptsBadgeX = tabletX + TABLET_W - 145;
        int ptsBadgeY = tabletY + 14;
        int ptsBadgeW = 132;
        int ptsBadgeH = 15;
        int ptsBadgeBg = (availablePts > 0) ? 0xDD7A121A : 0xDD252028;
        int ptsBadgeBorder = (availablePts > 0) ? 0xFFFFD700 : 0xFF55505A;

        graphics.fill(ptsBadgeX, ptsBadgeY, ptsBadgeX + ptsBadgeW, ptsBadgeY + ptsBadgeH, ptsBadgeBg);
        graphics.fill(ptsBadgeX, ptsBadgeY, ptsBadgeX + ptsBadgeW, ptsBadgeY + 1, ptsBadgeBorder);
        graphics.fill(ptsBadgeX, ptsBadgeY + ptsBadgeH - 1, ptsBadgeX + ptsBadgeW, ptsBadgeY + ptsBadgeH, ptsBadgeBorder);
        graphics.fill(ptsBadgeX, ptsBadgeY + 1, ptsBadgeX + 1, ptsBadgeY + ptsBadgeH - 1, ptsBadgeBorder);
        graphics.fill(ptsBadgeX + ptsBadgeW - 1, ptsBadgeY + 1, ptsBadgeX + ptsBadgeW, ptsBadgeY + ptsBadgeH - 1, ptsBadgeBorder);

        String pointsText = "Stat Points: " + availablePts;
        int ptsTextColor = (availablePts > 0) ? 0xFFFFF0A0 : 0xFFAAA5A0;
        graphics.centeredText(font, pointsText, ptsBadgeX + ptsBadgeW / 2, ptsBadgeY + 4, ptsTextColor);

        // 6. Two Columns of Stat Cards
        hoveredSlot = -1;
        hoveredPlus = -1;

        int slotW = 180;
        int slotH = 40;
        int startY = tabletY + headerBoxH + 9;
        int col0X = tabletX + 10;
        int col1X = tabletX + TABLET_W - slotW - 10;

        for (int i = 0; i < slots.size(); i++) {
            StatSlot slot = slots.get(i);
            int slotX = (slot.col() == 0) ? col0X : col1X;
            int slotY = startY + slot.row() * (slotH + 4);

            // Bounds for plus button
            int btnW = 22;
            int btnH = 22;
            int btnX = slotX + slotW - btnW - 6;
            int btnY = slotY + (slotH - btnH) / 2;

            plusButtons[i].x = btnX;
            plusButtons[i].y = btnY;
            plusButtons[i].w = btnW;
            plusButtons[i].h = btnH;

            boolean isPlusHover = (mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= btnY && mouseY <= btnY + btnH);
            boolean isSlotHover = (mouseX >= slotX && mouseX <= slotX + slotW && mouseY >= slotY && mouseY <= slotY + slotH);

            if (isPlusHover) {
                hoveredPlus = i;
            } else if (isSlotHover) {
                hoveredSlot = i;
            }

            // Stat Card Tray Background
            Identifier bgTex = (isSlotHover || isPlusHover) ? SLOT_BG_HOVER : SLOT_BG;
            graphics.blit(bgTex, slotX, slotY, slotX + slotW, slotY + slotH, 0.0f, 1.0f, 0.0f, 1.0f);

            // HD 64x64 Stat Badge Icon
            int iconSize = 32;
            int iconX = slotX + 4;
            int iconY = slotY + (slotH - iconSize) / 2;
            graphics.blit(slot.icon(), iconX, iconY, iconX + iconSize, iconY + iconSize, 0.0f, 1.0f, 0.0f, 1.0f);

            // Stat Name
            graphics.text(font, slot.name(), slotX + 40, slotY + 7, 0xFFFFE5B4, true);

            // Stat Value & Points Allocated
            String valStr = ClientStatsManager.getStatDisplayValue(slot.type());
            int allocated = ClientStatsManager.getStat(slot.type());
            String allocatedTag = (allocated > 0) ? " §7(§a+" + allocated + "§7)" : "";
            graphics.text(font, "§b" + valStr + allocatedTag, slotX + 40, slotY + 22, 0xFFFFFFFF, true);

            // [+] Allocation Button
            boolean canAdd = availablePts > 0;
            Identifier btnTex = canAdd ? (isPlusHover ? BTN_PLUS_HOVER : BTN_PLUS_NORM) : BTN_PLUS_DISABLED;
            graphics.blit(btnTex, btnX, btnY, btnX + btnW, btnY + btnH, 0.0f, 1.0f, 0.0f, 1.0f);
        }

        // 7. Right Column Fill Placeholder (shows class attribute synergy / tip)
        int tipY = startY + 3 * (slotH + 4);
        graphics.fill(col1X, tipY, col1X + slotW, tipY + slotH, 0x55150D1C);
        graphics.fill(col1X, tipY, col1X + slotW, tipY + 1, 0x66C5A059);
        graphics.fill(col1X, tipY + slotH - 1, col1X + slotW, tipY + slotH, 0x66C5A059);
        graphics.centeredText(font, "§6✦ Synergy Notice ✦", col1X + slotW / 2, tipY + 7, 0xFFFFD700);
        graphics.centeredText(font, "§8Gain 1 point per level up", col1X + slotW / 2, tipY + 20, 0xFFA0988A);

        // 8. Tooltip for hovered stat slot
        if (hoveredSlot >= 0 && hoveredPlus < 0) {
            StatSlot slot = slots.get(hoveredSlot);
            List<Component> tooltip = List.of(
                    Component.literal("§6§l" + slot.name()),
                    Component.literal("§7" + slot.desc()),
                    Component.literal("§eCurrent Points Invested: §f" + ClientStatsManager.getStat(slot.type())),
                    Component.literal("§eTotal Effective Value: §b" + ClientStatsManager.getStatDisplayValue(slot.type()))
            );
            graphics.setTooltipForNextFrame(font, tooltip, java.util.Optional.empty(), mouseX, mouseY);
        } else if (hoveredPlus >= 0) {
            StatSlot slot = slots.get(hoveredPlus);
            if (availablePts > 0) {
                List<Component> tooltip = List.of(
                        Component.literal("§a§lUpgrade " + slot.name()),
                        Component.literal("§7Click to invest §e1 Stat Point§7."),
                        Component.literal("§8" + slot.desc())
                );
                graphics.setTooltipForNextFrame(font, tooltip, java.util.Optional.empty(), mouseX, mouseY);
            } else {
                List<Component> tooltip = List.of(
                        Component.literal("§cNo Stat Points Available"),
                        Component.literal("§7Defeat hostile monsters or complete quests"),
                        Component.literal("§7to level up and earn more stat points!")
                );
                graphics.setTooltipForNextFrame(font, tooltip, java.util.Optional.empty(), mouseX, mouseY);
            }
        }

        // 9. Footer Hint
        graphics.centeredText(font, "§7Press §e[L]§7 or §e[Esc]§7 to close", tabletX + TABLET_W / 2, tabletY + TABLET_H + 8, 0xFFDDDDDD);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT || event.button() == 0) {
            double mx = event.x();
            double my = event.y();

            for (int i = 0; i < slots.size(); i++) {
                ButtonBounds b = plusButtons[i];
                if (mx >= b.x && mx <= b.x + b.w && my >= b.y && my <= b.y + b.h) {
                    if (ClientStatsManager.getAvailablePoints() > 0) {
                        StatSlot slot = slots.get(i);
                        ClientStatsManager.allocate(slot.type());
                        Minecraft.getInstance().getSoundManager().play(
                                SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.35f));
                        return true;
                    } else {
                        Minecraft.getInstance().getSoundManager().play(
                                SimpleSoundInstance.forUI(SoundEvents.VILLAGER_NO, 1.0f));
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int kc = event.keycode();
        if (kc == InputConstants.KEY_L || kc == InputConstants.KEY_ESCAPE) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }
}
