package com.sushifishpirate.sushirpg.client.quest;

import com.sushifishpirate.sushirpg.client.intro.IntroManager;
import com.sushifishpirate.sushirpg.network.SyncQuestPayload;
import com.sushifishpirate.sushirpg.quest.UiLayoutConfig;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Custom Quest Tracker HUD element.
 *
 * <p>Features:
 * <ul>
 *   <li>Rendered in the middle-left of the screen.</li>
 *   <li>RPG aesthetic with gold borders and dark obsidian background.</li>
 *   <li>Auto-wraps long descriptions and objective text.</li>
 *   <li>Displays objective progress bars with centered completion numbers.</li>
 *   <li>Displays an elegant "REWARDS:" section at the bottom.</li>
 *   <li>Disappears immediately when no quest is active or upon completion.</li>
 * </ul>
 */
public class QuestHudElement implements HudElement {

    // ── Scale & Geometry ──────────────────────────────────────────────────
    private static final float SCALE       = 0.90f; // sized nicely
    private static final int   LOGICAL_W   = 180;   // panel width
    private static final int   PAD         = 7;     // inner panel padding
    private static final int   LINE_H      = 11;    // line height per text row
    private static final int   BAR_H       = 9;     // progress bar height
    private static final int   BAR_PAD     = 3;     // vertical gap below progress bar
    private static final int   BULLET_W    = 7;     // bullet indent

    // ── Colours (0xAARRGGBB) ─────────────────────────────────────────────
    private static final int COL_TRAY_BG     = 0xDD0B0F19; // dark obsidian tray
    private static final int COL_BORDER      = 0xFFB4831B; // antique gold border
    private static final int COL_SEPARATOR   = 0xFF3E321E; // subtle golden separator
    private static final int COL_BAR_FILL    = 0xFFFBBF24; // radiant gold
    private static final int COL_BAR_FILL_B  = 0xFFD97706; // warm amber
    private static final int COL_BAR_DONE    = 0xFF34D399; // emerald green
    private static final int COL_BAR_DONE_B  = 0xFF059669;
    private static final int COL_TEXT_WHITE  = 0xFFFFFFFF;
    private static final int COL_TEXT_GRAY   = 0xFFAAAAAA;
    private static final int COL_TEXT_TEAL   = 0xFF2DD4BF;
    private static final int COL_TEXT_GREEN  = 0xFF34D399;
    private static final int COL_TEXT_GOLD   = 0xFFFBBF24;
    private static final int COL_TEXT_XP     = 0xFFFDE68A; // bright golden XP
    private static final int COL_TEXT_ITEM   = 0xFFE2E8F0; // soft silver white

    public static void register() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("sushirpg", "quest_hud"),
                new QuestHudElement()
        );
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        if (IntroManager.isActive()) return;
        if (!ClientQuestManager.hasQuests()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        // Collect only active (incomplete) quests (at most 1)
        List<SyncQuestPayload.QuestEntry> active = new ArrayList<>();
        for (SyncQuestPayload.QuestEntry q : ClientQuestManager.getActiveQuests()) {
            if (!q.completed()) active.add(q);
        }

        // If no active quest, UI completely disappears
        if (active.isEmpty()) return;

        Font font = mc.font;
        int screenW = graphics.guiWidth();
        int screenH = graphics.guiHeight();

        // SushiRPG-themed compact Quest Tracker on the middle-right (no long description)
        int panelW = 156;
        int pad = 8;
        int lineH = 12;

        int wrapW = panelW - pad * 2;
        int cH = 0;
        for (SyncQuestPayload.QuestEntry quest : active) {
            cH += font.split(Component.literal("§6§l" + quest.title()), wrapW).size() * lineH + 3;
            for (SyncQuestPayload.ObjectiveEntry obj : quest.objectives()) {
                if (obj.complete()) continue;
                String prefix = "§e◆ §f";
                String prog = " §7(" + obj.progress() + "/" + obj.required() + ")";
                cH += font.split(Component.literal(prefix + obj.description() + prog), wrapW).size() * lineH;
                break; // Show objectives 1 by 1 on their respective turn
            }
            cH += 2;
        }
        int panelH = cH + pad * 2 - 2;
        int x = screenW - panelW - 10;
        int y = (screenH - panelH) / 2;

        // Dark obsidian/crimson RPG panel with gold trim & corner studs
        graphics.fill(x - 1, y - 1, x + panelW + 1, y + panelH + 1, 0xFF8C6220);
        graphics.fill(x, y, x + panelW, y + panelH, 0xCC120D10);
        // Gold corner studs
        graphics.fill(x, y, x + 2, y + 2, 0xFFFFD266);
        graphics.fill(x + panelW - 2, y, x + panelW, y + 2, 0xFFFFD266);
        graphics.fill(x, y + panelH - 2, x + 2, y + panelH, 0xFFFFD266);
        graphics.fill(x + panelW - 2, y + panelH - 2, x + panelW, y + panelH, 0xFFFFD266);

        int yCur = y + pad;
        for (SyncQuestPayload.QuestEntry quest : active) {
            for (var tLine : font.split(Component.literal("§6§l" + quest.title()), wrapW)) {
                graphics.text(font, tLine, x + pad, yCur, 0xFFFFD266, true);
                yCur += lineH;
            }
            yCur += 3;

            for (SyncQuestPayload.ObjectiveEntry obj : quest.objectives()) {
                if (obj.complete()) continue;
                String prefix = "§e◆ §f";
                String prog = " §7(" + obj.progress() + "/" + obj.required() + ")";
                for (var oLine : font.split(Component.literal(prefix + obj.description() + prog), wrapW)) {
                    graphics.text(font, oLine, x + pad + 1, yCur, 0xFFFFFFFF, true);
                    yCur += lineH;
                }
                break; // Show objectives 1 by 1 on their respective turn
            }
            yCur += 2;
        }
        if (true) return;

        int maxTextW = LOGICAL_W - (PAD * 2);
        int maxObjTextW = maxTextW - BULLET_W;

        // ── Calculate dynamic height based on wrapped text & rewards ─────
        int contentH = LINE_H + 5; // "QUEST TRACKER" header + separator line

        for (SyncQuestPayload.QuestEntry quest : active) {
            contentH += LINE_H; // Title line
            List<String> descLines = wrapText(font, quest.description(), maxTextW);
            contentH += descLines.size() * LINE_H; // Wrapped description lines

            for (SyncQuestPayload.ObjectiveEntry obj : quest.objectives()) {
                List<String> objLines = wrapText(font, obj.description(), maxObjTextW);
                contentH += objLines.size() * LINE_H; // Wrapped objective lines
                if (obj.required() > 1) {
                    contentH += BAR_H + BAR_PAD; // Progress bar
                }
            }

            // If this is the reach_village quest, add height for distance meter
            if ("reach_village".equals(quest.questId()) && ClientWaypointManager.hasTarget()) {
                contentH += LINE_H + 2;
            }

            if (quest.readyToTurnIn()) {
                contentH += LINE_H + 2; // "Return to Quest Giver" line
            }

            // Rewards section height
            boolean hasRewards = quest.xpReward() > 0 || !quest.itemRewards().isEmpty();
            if (hasRewards) {
                contentH += 5; // separator gap
                contentH += LINE_H; // "REWARDS:" label
                if (quest.xpReward() > 0) {
                    contentH += LINE_H; // XP reward line
                }
                contentH += quest.itemRewards().size() * LINE_H; // Item rewards
            }
            contentH += 2;
        }

        int logicalH = contentH + (PAD * 2);

        // ── Resolve position on screen ────────────────────────────────────
        int actualW = (int) (LOGICAL_W * SCALE);
        int actualH = (int) (logicalH * SCALE);
        int actualX = screenW - actualW - 10;
        int actualY = (screenH - actualH) / 2;

        // ── Render scaled panel ───────────────────────────────────────────
        graphics.pose().pushMatrix();
        graphics.pose().translate(actualX, actualY);
        graphics.pose().scale(SCALE, SCALE);

        // 1. Sleek RPG panel with left gold accent bar
        graphics.fill(0, 0, LOGICAL_W, logicalH, 0xCC121622);
        graphics.fill(0, 0, 3, logicalH, 0xFFFFC845);

        int cy = PAD;

        // 2. "QUEST TRACKER" Header
        graphics.text(font, Component.literal("QUEST TRACKER"), PAD, cy, COL_TEXT_GOLD);
        cy += LINE_H + 1;
        // Golden accent separator
        graphics.fill(PAD, cy, LOGICAL_W - PAD, cy + 1, COL_BORDER);
        cy += 4;

        // 3. Render the active quest
        for (SyncQuestPayload.QuestEntry quest : active) {
            // Quest Title (White)
            graphics.text(font, Component.literal(quest.title()), PAD, cy, COL_TEXT_WHITE);
            cy += LINE_H;

            // Description (Wrapped, Gray)
            List<String> descLines = wrapText(font, quest.description(), maxTextW);
            for (String line : descLines) {
                graphics.text(font, Component.literal(line), PAD, cy, COL_TEXT_GRAY);
                cy += LINE_H;
            }

            // Objectives
            for (SyncQuestPayload.ObjectiveEntry obj : quest.objectives()) {
                boolean done = obj.complete();
                String bullet = done ? "\u2714 " : "\u25cf ";
                int bColor = done ? COL_TEXT_GREEN : COL_TEXT_TEAL;
                int tColor = done ? COL_TEXT_GREEN : COL_TEXT_WHITE;

                List<String> objLines = wrapText(font, obj.description(), maxObjTextW);
                for (int i = 0; i < objLines.size(); i++) {
                    String prefix = (i == 0) ? bullet : "  ";
                    int color = (i == 0) ? bColor : tColor;
                    graphics.text(font, Component.literal(prefix + objLines.get(i)),
                            PAD + (i == 0 ? 0 : 2), cy, color);
                    cy += LINE_H;
                }

                // Objective Progress Bar (if required count > 1)
                if (obj.required() > 1) {
                    cy = renderProgressBar(graphics, font, obj, PAD + BULLET_W, cy, done);
                }
            }

            // Village distance display specifically for reach_village quest
            if ("reach_village".equals(quest.questId())) {
                Optional<BlockPos> targetOpt = ClientWaypointManager.getTarget();
                if (targetOpt.isPresent()) {
                    BlockPos target = targetOpt.get();
                    double dx = target.getX() + 0.5 - mc.player.getX();
                    double dz = target.getZ() + 0.5 - mc.player.getZ();
                    int dist = (int) Math.round(Math.sqrt(dx * dx + dz * dz));
                    graphics.text(font, Component.literal("  §eDistance: §f" + dist + "m away"), PAD, cy, 0xFFFBBF24);
                    cy += LINE_H + 2;
                }
            }

            // Ready to turn in notice
            if (quest.readyToTurnIn()) {
                cy += 2;
                graphics.text(font, Component.literal("§a§l✔ Return to Quest Giver"), PAD, cy, 0xFF34D399);
                cy += LINE_H;
            }

            // ── 4. REWARDS SECTION ────────────────────────────────────────
            boolean hasRewards = quest.xpReward() > 0 || !quest.itemRewards().isEmpty();
            if (hasRewards) {
                cy += 3;
                // Separator line
                graphics.fill(PAD, cy, LOGICAL_W - PAD, cy + 1, COL_SEPARATOR);
                cy += 4;

                // "REWARDS:" Header
                graphics.text(font, Component.literal("REWARDS:"), PAD, cy, COL_TEXT_GOLD);
                cy += LINE_H;

                // Experience Reward
                if (quest.xpReward() > 0) {
                    graphics.text(font, Component.literal("✦ +" + quest.xpReward() + " Experience"),
                            PAD + 4, cy, COL_TEXT_XP);
                    cy += LINE_H;
                }

                // Item Rewards
                for (String item : quest.itemRewards()) {
                    graphics.text(font, Component.literal("✦ " + item),
                            PAD + 4, cy, COL_TEXT_ITEM);
                    cy += LINE_H;
                }
            }
        }

        graphics.pose().popMatrix();
    }

    // ── Progress Bar Helper ───────────────────────────────────────────────
    private int renderProgressBar(GuiGraphicsExtractor graphics, Font font,
                                  SyncQuestPayload.ObjectiveEntry obj,
                                  int barX, int barY, boolean done) {
        int barW = LOGICAL_W - PAD - barX;

        // 1. Dark background with gold border
        graphics.fill(barX - 1, barY - 1, barX + barW + 1, barY + BAR_H + 1, COL_BORDER);
        graphics.fill(barX, barY, barX + barW, barY + BAR_H, 0xFF111520);

        // 2. Gradient Fill
        float pct = Mth.clamp((float) obj.progress() / obj.required(), 0f, 1f);
        int fillW = (int) (barW * pct);
        if (fillW > 0) {
            int topCol = done ? COL_BAR_DONE : COL_BAR_FILL;
            int botCol = done ? COL_BAR_DONE_B : COL_BAR_FILL_B;
            int midY = barY + BAR_H / 2;
            graphics.fill(barX, barY, barX + fillW, midY, topCol);
            graphics.fill(barX, midY, barX + fillW, barY + BAR_H, botCol);
        }

        // 3. Centered "X/Y" text inside the progress bar
        String progText = obj.progress() + "/" + obj.required();
        graphics.centeredText(font, Component.literal(progText), barX + (barW / 2), barY, COL_TEXT_WHITE);

        return barY + BAR_H + BAR_PAD;
    }

    // ── Word Wrapping Helper ──────────────────────────────────────────────
    private static List<String> wrapText(Font font, String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return lines;
        }

        if (font.width(text) <= maxWidth) {
            lines.add(text);
            return lines;
        }

        String[] words = text.split(" ");
        StringBuilder current = new StringBuilder();

        for (String word : words) {
            String test = current.isEmpty() ? word : current + " " + word;
            if (font.width(test) <= maxWidth) {
                current = new StringBuilder(test);
            } else {
                if (!current.isEmpty()) {
                    lines.add(current.toString());
                }
                current = new StringBuilder(word);
            }
        }

        if (!current.isEmpty()) {
            lines.add(current.toString());
        }

        return lines;
    }
}
