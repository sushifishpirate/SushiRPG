package com.sushifishpirate.sushirpg.client.npc;

import com.mojang.blaze3d.platform.InputConstants;
import com.sushifishpirate.sushirpg.network.QuestDialogueResponsePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Pose;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.npc.villager.Villager;

import java.util.ArrayList;
import java.util.List;

/**
 * Modern RPG Dialogue Screen — clean dark panels with soft gradients,
 * rounded corners, and subtle glow accents (Genshin Impact-inspired).
 *
 * <ul>
 *   <li>Frosted dark translucent backdrop with animated fade-in.</li>
 *   <li>Wide cinematic dialogue panel with gradient background and soft border glow.</li>
 *   <li>Elegant NPC nameplate with accent underline.</li>
 *   <li>Large villager portrait rendered in a left-side viewport.</li>
 *   <li>Typewriter text reveal with skip/advance on Shift/Space/Click.</li>
 *   <li>Pill-shaped action buttons with hover glow.</li>
 * </ul>
 */
public class NpcDialogueScreen extends Screen {

    // ── Data ──────────────────────────────────────────────────────────────
    private final Villager villager;
    private final int villagerId;
    private final String npcName;
    private final String questId;
    private final int dialogueState; // 0=OFFER, 1=IN_PROGRESS, 2=READY_TO_TURN_IN, 3=BUSY
    private final List<String> lines;

    // ── Typewriter State ──────────────────────────────────────────────────
    private int currentLineIndex = 0;
    private int visibleChars = 0;
    private boolean currentLineFinished = false;

    // ── Animation ─────────────────────────────────────────────────────────
    private float fadeIn = 0f;       // 0→1 over ~0.3s
    private long openTick = -1;

    // ── Button Hit Zones ──────────────────────────────────────────────────
    private int btn1X, btn1Y, btn1W, btn1H;
    private int btn2X, btn2Y, btn2W, btn2H;

    // ── Colour Palette ────────────────────────────────────────────────────
    // Panel
    private static final int COL_PANEL_BG      = 0xE6101420;  // rich dark navy, high opacity
    private static final int COL_PANEL_BG_TOP  = 0xE6181D30;  // slightly lighter top gradient band
    private static final int COL_PANEL_BORDER  = 0xFF2A3050;  // soft steel-blue border
    private static final int COL_GLOW          = 0x305B8DEF;  // soft blue glow aura
    private static final int COL_GLOW_BOTTOM   = 0x20405880;  // subtle glow below panel

    // Nameplate
    private static final int COL_NAME_BG       = 0xE6141828;  // dark chip
    private static final int COL_NAME_ACCENT   = 0xFF5B8DEF;  // accent blue underline
    private static final int COL_NAME_TEXT     = 0xFFE8ECF4;  // bright white-blue

    // Text
    private static final int COL_DIALOGUE_TEXT  = 0xFFD8DEE9;  // soft white
    private static final int COL_HINT_TEXT      = 0xFF5A6070;  // muted hint

    // Buttons
    private static final int COL_BTN_ACCEPT_BG     = 0xFF1A6B3D; // muted green
    private static final int COL_BTN_ACCEPT_HOVER  = 0xFF22C55E; // bright green
    private static final int COL_BTN_ACCEPT_GLOW   = 0x3022C55E;
    private static final int COL_BTN_DECLINE_BG    = 0xFF6B1A1A; // muted red
    private static final int COL_BTN_DECLINE_HOVER = 0xFFEF4444; // bright red
    private static final int COL_BTN_DECLINE_GLOW  = 0x30EF4444;
    private static final int COL_BTN_REWARD_BG     = 0xFF6B5A1A; // warm amber
    private static final int COL_BTN_REWARD_HOVER  = 0xFFFBBF24; // bright gold
    private static final int COL_BTN_REWARD_GLOW   = 0x30FBBF24;
    private static final int COL_BTN_CLOSE_BG      = 0xFF283040; // neutral slate
    private static final int COL_BTN_CLOSE_HOVER   = 0xFF3E4A60;
    private static final int COL_BTN_TEXT          = 0xFFFFFFFF;

    // ── Indicator dot animation ───────────────────────────────────────────
    private static final int COL_INDICATOR      = 0xFF5B8DEF;

    public NpcDialogueScreen(Villager villager, int villagerId, String npcName,
                             String questId, int dialogueState, List<String> lines) {
        super(Component.literal("NPC Dialogue"));
        this.villager = villager;
        this.villagerId = villagerId;
        this.npcName = npcName;
        this.questId = questId;
        this.dialogueState = dialogueState;
        this.lines = (lines != null && !lines.isEmpty()) ? lines : List.of("...");
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ── Render ─────────────────────────────────────────────────────────────
    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        Font font = this.font;
        long tick = System.currentTimeMillis();
        if (openTick < 0) openTick = tick;

        // Smooth fade in (0→1 over 300ms)
        fadeIn = Mth.clamp((tick - openTick) / 300f, 0f, 1f);
        int backdropAlpha = (int) (fadeIn * 0x80);

        // ── 1. Full-screen Frosted Backdrop ──────────────────────────────
        g.fill(0, 0, width, height, (backdropAlpha << 24));

        // ── 2. Panel Geometry ────────────────────────────────────────────
        // Cinematic wide panel across bottom
        int panelMarginX = Math.max(20, width / 12);
        int panelH = 110;
        int panelX = panelMarginX;
        int panelY = height - panelH - 20;
        int panelW = width - panelMarginX * 2;

        // Slide-up animation
        int slideOffset = (int) ((1f - fadeIn) * 30);
        panelY += slideOffset;

        // ── 3. Panel Glow Aura ───────────────────────────────────────────
        // Top glow fringe
        g.fill(panelX - 2, panelY - 3, panelX + panelW + 2, panelY, COL_GLOW);
        // Bottom glow
        g.fill(panelX - 1, panelY + panelH, panelX + panelW + 1, panelY + panelH + 2, COL_GLOW_BOTTOM);
        // Side glows
        g.fill(panelX - 3, panelY, panelX, panelY + panelH, COL_GLOW);
        g.fill(panelX + panelW, panelY, panelX + panelW + 3, panelY + panelH, COL_GLOW);

        // ── 4. Panel Background (two-band gradient) ──────────────────────
        int gradientSplit = panelY + 20;
        // Top band (lighter)
        g.fill(panelX, panelY, panelX + panelW, gradientSplit, COL_PANEL_BG_TOP);
        // Bottom band (darker)
        g.fill(panelX, gradientSplit, panelX + panelW, panelY + panelH, COL_PANEL_BG);

        // ── 5. Panel Border (1px crisp lines) ────────────────────────────
        // Top
        g.fill(panelX + 2, panelY, panelX + panelW - 2, panelY + 1, COL_PANEL_BORDER);
        // Bottom
        g.fill(panelX + 2, panelY + panelH - 1, panelX + panelW - 2, panelY + panelH, COL_PANEL_BORDER);
        // Left
        g.fill(panelX, panelY + 2, panelX + 1, panelY + panelH - 2, COL_PANEL_BORDER);
        // Right
        g.fill(panelX + panelW - 1, panelY + 2, panelX + panelW, panelY + panelH - 2, COL_PANEL_BORDER);
        // Rounded corners (single pixel insets)
        g.fill(panelX + 1, panelY + 1, panelX + 2, panelY + 2, COL_PANEL_BORDER);
        g.fill(panelX + panelW - 2, panelY + 1, panelX + panelW - 1, panelY + 2, COL_PANEL_BORDER);
        g.fill(panelX + 1, panelY + panelH - 2, panelX + 2, panelY + panelH - 1, COL_PANEL_BORDER);
        g.fill(panelX + panelW - 2, panelY + panelH - 2, panelX + panelW - 1, panelY + panelH - 1, COL_PANEL_BORDER);

        // Subtle inner highlight line across top
        g.fill(panelX + 4, panelY + 1, panelX + panelW - 4, panelY + 2, 0x18FFFFFF);

        // ── 6. Villager Portrait on Left ─────────────────────────────────
        int portraitAreaW = Math.min(120, panelW / 4);
        if (villager != null) {
            int entityLeft   = panelX + 8;
            int entityRight  = panelX + portraitAreaW - 4;
            int entityTop    = panelY - 80;
            int entityBottom = panelY + panelH - 8;
            int entityScale  = Math.min(70, (entityBottom - entityTop) / 3);

            // Subtle portrait backdrop chip
            g.fill(entityLeft - 2, panelY + 4, entityRight + 2, panelY + panelH - 4, 0x20FFFFFF);

            try {
                renderVillagerPortrait(g, entityLeft, entityTop, entityRight, entityBottom,
                        entityScale, 0.0f, mouseX, mouseY, villager);
            } catch (Exception ignored) {}
        }

        // Vertical separator line between portrait and text
        int sepX = panelX + portraitAreaW;
        g.fill(sepX, panelY + 8, sepX + 1, panelY + panelH - 8, 0x30FFFFFF);

        // ── 7. Nameplate ─────────────────────────────────────────────────
        int textAreaX = sepX + 14;
        int npW = Math.max(100, font.width(npcName) + 24);
        int npH = 16;
        int npX = textAreaX;
        int npY = panelY - npH - 4 + slideOffset;

        // Nameplate chip background
        drawRoundedRect(g, npX, npY, npW, npH, COL_NAME_BG);
        // Accent underline
        g.fill(npX + 4, npY + npH - 2, npX + npW - 4, npY + npH - 1, COL_NAME_ACCENT);
        // Name text
        g.text(font, Component.literal(npcName), npX + 12, npY + 4, COL_NAME_TEXT);
        // Small diamond icon before name
        g.text(font, Component.literal("◆"), npX + 3, npY + 4, COL_NAME_ACCENT);

        // ── 8. Typewriter Dialogue Text ──────────────────────────────────
        String currentFullLine = lines.get(currentLineIndex);

        // Advance typewriter (2 chars per frame ≈ 40-120 chars/sec)
        if (!currentLineFinished) {
            visibleChars = Math.min(currentFullLine.length(), visibleChars + 2);
            if (visibleChars >= currentFullLine.length()) {
                currentLineFinished = true;
            }
        }

        String displayedText = currentFullLine.substring(0, Math.min(visibleChars, currentFullLine.length()));
        int textMaxW = panelX + panelW - textAreaX - 16;
        List<String> wrapped = wrapText(font, displayedText, textMaxW);

        int textY = panelY + 14;
        for (String wLine : wrapped) {
            g.text(font, Component.literal(wLine), textAreaX, textY, COL_DIALOGUE_TEXT);
            textY += 13;
        }

        // ── 9. Continue Indicator ────────────────────────────────────────
        boolean isLastLine = (currentLineIndex >= lines.size() - 1);
        if (currentLineFinished && !isLastLine) {
            // Animated bouncing triangle indicator
            float bounce = (float) Math.sin((tick % 1000) / 1000.0 * Math.PI * 2) * 2;
            int indX = panelX + panelW - 20;
            int indY = panelY + panelH - 18 + (int) bounce;
            g.text(font, Component.literal("▼"), indX, indY, COL_INDICATOR);
        } else if (!currentLineFinished) {
            // Hint text while typing
            g.text(font, Component.literal("Click to skip"), panelX + panelW - font.width("Click to skip") - 12,
                    panelY + panelH - 16, COL_HINT_TEXT);
        }

        // ── 10. Action Buttons (on last line when finished) ──────────────
        if (isLastLine && currentLineFinished) {
            renderActionButtons(g, font, textAreaX, panelY, panelW - portraitAreaW - 14, panelH, mouseX, mouseY);
        }
    }

    // ── Villager Portrait Renderer without nametag ───────────────────────
    @SuppressWarnings("unchecked")
    private static void renderVillagerPortrait(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2,
                                               int scale, float yOffset, float mouseX, float mouseY, Villager entity) {
        float centerX = (x1 + x2) / 2.0F;
        float centerY = (y1 + y2) / 2.0F;
        float xDiff = (float) Math.atan((centerX - mouseX) / 40.0F);
        float yDiff = (float) Math.atan((centerY - mouseY) / 40.0F);

        Quaternionf qZ = new Quaternionf().rotateZ((float) Math.PI);
        Quaternionf qX = new Quaternionf().rotateX(yDiff * 20.0F * 0.017453292F);
        qZ.mul(qX);

        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        EntityRenderer<? super Villager, ?> rawRenderer = (EntityRenderer<? super Villager, ?>) dispatcher.getRenderer(entity);
        EntityRenderState renderState = rawRenderer.createRenderState(entity, 1.0F);
        renderState.shadowPieces.clear();
        renderState.outlineColor = 0;
        // Suppress nametag rendering over portrait in UI
        renderState.nameTag = null;

        if (renderState instanceof LivingEntityRenderState livingState) {
            livingState.bodyRot = 180.0F + xDiff * 20.0F;
            livingState.yRot = xDiff * 20.0F;
            if (livingState.pose != Pose.FALL_FLYING) {
                livingState.xRot = -yDiff * 20.0F;
            } else {
                livingState.xRot = 0.0F;
            }
            livingState.boundingBoxWidth /= livingState.scale;
            livingState.boundingBoxHeight /= livingState.scale;
            livingState.scale = 1.0F;
        }

        Vector3f translation = new Vector3f(0.0F, renderState.boundingBoxHeight / 2.0F + yOffset, 0.0F);
        g.entity(renderState, (float) scale, translation, qZ, qX, x1, y1, x2, y2);
    }

    // ── Rounded Rect Helper (pixel-art "rounded" corners) ─────────────────
    private static void drawRoundedRect(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        // Body
        g.fill(x + 2, y, x + w - 2, y + h, color);
        // Left/right side columns
        g.fill(x, y + 2, x + 2, y + h - 2, color);
        g.fill(x + w - 2, y + 2, x + w, y + h - 2, color);
        // Corner pixels
        g.fill(x + 1, y + 1, x + 2, y + 2, color);
        g.fill(x + w - 2, y + 1, x + w - 1, y + 2, color);
        g.fill(x + 1, y + h - 2, x + 2, y + h - 1, color);
        g.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, color);
    }

    // ── Pill Button Helper ────────────────────────────────────────────────
    private static void drawPillButton(GuiGraphicsExtractor g, Font font,
                                       int x, int y, int w, int h,
                                       String text, int bgColor, int glowColor, boolean hovered) {
        // Glow aura when hovered
        if (hovered) {
            g.fill(x - 1, y - 1, x + w + 1, y + h + 1, glowColor);
        }
        // Button body
        drawRoundedRect(g, x, y, w, h, bgColor);
        // Top highlight
        g.fill(x + 3, y + 1, x + w - 3, y + 2, 0x18FFFFFF);
        // Text centered
        g.centeredText(font, Component.literal(text), x + w / 2, y + (h - 8) / 2, COL_BTN_TEXT);
    }

    // ── Action Buttons ────────────────────────────────────────────────────
    private void renderActionButtons(GuiGraphicsExtractor g, Font font,
                                     int areaX, int panelY, int areaW, int panelH,
                                     int mouseX, int mouseY) {
        int btnH = 20;
        int btnY = panelY + panelH - btnH - 10;

        if (dialogueState == 0) { // OFFER: Accept + Decline
            btn1W = 110;
            btn1H = btnH;
            btn2W = 90;
            btn2H = btnH;
            int totalBtnW = btn1W + 8 + btn2W;
            btn1X = areaX + areaW - totalBtnW;
            btn1Y = btnY;
            btn2X = btn1X + btn1W + 8;
            btn2Y = btnY;

            boolean h1 = isHovered(mouseX, mouseY, btn1X, btn1Y, btn1W, btn1H);
            boolean h2 = isHovered(mouseX, mouseY, btn2X, btn2Y, btn2W, btn2H);

            drawPillButton(g, font, btn1X, btn1Y, btn1W, btn1H,
                    "✔ Accept Quest",
                    h1 ? COL_BTN_ACCEPT_HOVER : COL_BTN_ACCEPT_BG,
                    COL_BTN_ACCEPT_GLOW, h1);
            drawPillButton(g, font, btn2X, btn2Y, btn2W, btn2H,
                    "✖ Decline",
                    h2 ? COL_BTN_DECLINE_HOVER : COL_BTN_DECLINE_BG,
                    COL_BTN_DECLINE_GLOW, h2);

        } else if (dialogueState == 2) { // READY TO TURN IN
            btn1W = 130;
            btn1H = btnH + 2;
            btn1X = areaX + areaW - btn1W;
            btn1Y = btnY - 1;

            boolean h = isHovered(mouseX, mouseY, btn1X, btn1Y, btn1W, btn1H);
            drawPillButton(g, font, btn1X, btn1Y, btn1W, btn1H,
                    "★ Claim Reward",
                    h ? COL_BTN_REWARD_HOVER : COL_BTN_REWARD_BG,
                    COL_BTN_REWARD_GLOW, h);

        } else { // IN_PROGRESS or BUSY
            btn1W = 70;
            btn1H = btnH;
            btn1X = areaX + areaW - btn1W;
            btn1Y = btnY;

            boolean h = isHovered(mouseX, mouseY, btn1X, btn1Y, btn1W, btn1H);
            drawPillButton(g, font, btn1X, btn1Y, btn1W, btn1H,
                    "Close",
                    h ? COL_BTN_CLOSE_HOVER : COL_BTN_CLOSE_BG,
                    0x20FFFFFF, h);
        }
    }

    // ── Input Handling ────────────────────────────────────────────────────
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();

        boolean isLastLine = (currentLineIndex >= lines.size() - 1);
        if (isLastLine && currentLineFinished) {
            if (dialogueState == 0) {
                if (isHovered(mx, my, btn1X, btn1Y, btn1W, btn1H)) {
                    playClick();
                    ClientPlayNetworking.send(new QuestDialogueResponsePayload(villagerId, questId, 1));
                    onClose();
                    return true;
                }
                if (isHovered(mx, my, btn2X, btn2Y, btn2W, btn2H)) {
                    playClick();
                    ClientPlayNetworking.send(new QuestDialogueResponsePayload(villagerId, questId, 0));
                    onClose();
                    return true;
                }
            } else if (dialogueState == 2) {
                if (isHovered(mx, my, btn1X, btn1Y, btn1W, btn1H)) {
                    playClick();
                    ClientPlayNetworking.send(new QuestDialogueResponsePayload(villagerId, questId, 2));
                    onClose();
                    return true;
                }
            } else {
                if (isHovered(mx, my, btn1X, btn1Y, btn1W, btn1H)) {
                    playClick();
                    onClose();
                    return true;
                }
            }
        }

        advanceOrSkip();
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keycode = event.keycode();
        if (keycode == InputConstants.KEY_LSHIFT || keycode == InputConstants.KEY_RSHIFT
                || keycode == InputConstants.KEY_SPACE || keycode == InputConstants.KEY_RETURN
                || keycode == InputConstants.KEY_NUMPADENTER) {
            advanceOrSkip();
            return true;
        }
        if (keycode == InputConstants.KEY_ESCAPE) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    private void advanceOrSkip() {
        if (!currentLineFinished) {
            visibleChars = lines.get(currentLineIndex).length();
            currentLineFinished = true;
        } else if (currentLineIndex < lines.size() - 1) {
            currentLineIndex++;
            visibleChars = 0;
            currentLineFinished = false;
            playClick();
        }
    }

    private void playClick() {
        Minecraft.getInstance().getSoundManager().play(
                SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f)
        );
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    private static boolean isHovered(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static List<String> wrapText(Font font, String text, int maxWidth) {
        List<String> result = new ArrayList<>();
        if (text == null || text.isEmpty()) return result;
        if (maxWidth <= 0) {
            result.add(text);
            return result;
        }
        if (font.width(text) <= maxWidth) {
            result.add(text);
            return result;
        }

        String[] words = text.split(" ");
        StringBuilder cur = new StringBuilder();
        for (String w : words) {
            String test = cur.isEmpty() ? w : cur + " " + w;
            if (font.width(test) <= maxWidth) {
                cur = new StringBuilder(test);
            } else {
                if (!cur.isEmpty()) result.add(cur.toString());
                cur = new StringBuilder(w);
            }
        }
        if (!cur.isEmpty()) result.add(cur.toString());
        return result;
    }
}
