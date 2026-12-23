package com.sushifishpirate.sushirpg.client.npc;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.network.FinishSebastianDialoguePayload;
import com.sushifishpirate.sushirpg.sound.SushirpgSounds;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

/**
 * Unskippable, auto-advancing RPG Dialogue Box for Sebastian (Quest 1),
 * switching speakers between Sebastian and Adam with a smooth slide-up + fade-in transition.
 */
public class SebastianDialogueScreen extends Screen {

    private static final Identifier SEBASTIAN_PORTRAIT = Sushirpg.id("textures/gui/sebastian_portrait.png");
    private static final Identifier ADAM_PORTRAIT = Sushirpg.id("textures/gui/adam_portrait.png");

    private record Line(String speaker, Identifier portrait, int tabColor, String text) {}

    private static final List<Line> LINES = List.of(
        new Line("Sebastian", SEBASTIAN_PORTRAIT, 0xFF355A8A, "Well, well... who's this you've brought me, Adam?"),
        new Line("Adam", ADAM_PORTRAIT, 0xFF6B4C3B, "This is the one I told you about. They'll need proper equipment if they're going to survive out there."),
        new Line("Sebastian", SEBASTIAN_PORTRAIT, 0xFF355A8A, "Ah, I see. Another newcomer, eh?"),
        new Line("Sebastian", SEBASTIAN_PORTRAIT, 0xFF355A8A, "Name's Sebastian. I'm the Master Smith around here. Weapons, armor, repairs... you name it, I can make it."),
        new Line("Sebastian", SEBASTIAN_PORTRAIT, 0xFF355A8A, "Out there, your equipment can mean the difference between life and death."),
        new Line("Sebastian", SEBASTIAN_PORTRAIT, 0xFF355A8A, "Before you go wandering into the wild, you'll need something better than whatever you're carrying now."),
        new Line("Sebastian", SEBASTIAN_PORTRAIT, 0xFF355A8A, "Let's see what we can do for you.")
    );

    private int currentLine = 0;
    private int visibleChars = 0;
    private int waitTicksAfterVoice = 0;
    private int lineElapsedTicks = 0;
    private int transitionTicks = 0;
    private static final int TRANSITION_DURATION = 7; // ~0.35s smooth slide-up & fade-in
    private SoundInstance activeVoice = null;
    private float savedMusicVolume = -1.0f;

    public SebastianDialogueScreen() {
        super(Component.literal("Sebastian"));
    }

    @Override
    protected void init() {
        super.init();
        int boxW = Math.min(this.width - 140, 420);
        int boxH = 74;
        int boxX = (this.width - boxW) / 2 + 28;
        int boxY = this.height - boxH - 28;
        int btnW = 46;
        int btnH = 16;
        int btnX = boxX + boxW - btnW - 6;
        int btnY = boxY + boxH - btnH - 5;
        this.addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
            Component.literal("Skip ▶"),
            btn -> skipOneLine()
        ).bounds(btnX, btnY, btnW, btnH).build());

        Minecraft mc = Minecraft.getInstance();
        savedMusicVolume = mc.options.getSoundSourceVolume(SoundSource.MUSIC);
        mc.options.getSoundSourceOptionInstance(SoundSource.MUSIC).set((double) Math.min(savedMusicVolume, 0.12f));
        transitionTicks = 0;
        playVoiceForLine(currentLine);
    }

    private void skipOneLine() {
        waitTicksAfterVoice = 0;
        if (currentLine + 1 < LINES.size()) {
            String prevSpeaker = LINES.get(currentLine).speaker();
            currentLine++;
            visibleChars = 0;
            lineElapsedTicks = 0;
            if (!prevSpeaker.equals(LINES.get(currentLine).speaker())) {
                transitionTicks = 0;
            }
            playVoiceForLine(currentLine);
        } else {
            stopVoice();
            ClientPlayNetworking.send(new FinishSebastianDialoguePayload());
            this.onClose();
        }
    }

    @Override
    public void tick() {
        super.tick();
        lineElapsedTicks++;
        if (transitionTicks < TRANSITION_DURATION) {
            transitionTicks++;
        }
        String full = LINES.get(currentLine).text();
        if (visibleChars < full.length()) {
            visibleChars = Math.min(full.length(), visibleChars + 2);
        }

        Minecraft mc = Minecraft.getInstance();
        boolean voicePlaying = activeVoice != null && mc.getSoundManager().isActive(activeVoice);
        if (!voicePlaying && visibleChars >= full.length()) {
            waitTicksAfterVoice++;
            if (waitTicksAfterVoice >= 10) {
                waitTicksAfterVoice = 0;
                if (currentLine + 1 < LINES.size()) {
                    String prevSpeaker = LINES.get(currentLine).speaker();
                    currentLine++;
                    visibleChars = 0;
                    lineElapsedTicks = 0;
                    if (!prevSpeaker.equals(LINES.get(currentLine).speaker())) {
                        transitionTicks = 0;
                    }
                    playVoiceForLine(currentLine);
                } else {
                    stopVoice();
                    ClientPlayNetworking.send(new FinishSebastianDialoguePayload());
                    this.onClose();
                }
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        Line line = LINES.get(currentLine);

        float raw = Math.min(1.0f, (transitionTicks + partialTick) / (float) TRANSITION_DURATION);
        float ease = 1.0f - (float) Math.pow(1.0f - raw, 3.0);
        int slideY = Math.round((1.0f - ease) * 28.0f);
        int alpha = Math.max(10, Math.min(255, Math.round(ease * 255.0f)));

        int boxW = Math.min(this.width - 140, 420);
        int boxH = 74;
        int boxX = (this.width - boxW) / 2 + 28;
        int boxY = this.height - boxH - 28 + slideY;

        // Portrait on left
        int portW = 84;
        int portH = 77;
        int portX = boxX - portW - 8;
        int portY = boxY + boxH - portH;
        g.blit(RenderPipelines.GUI_TEXTURED, line.portrait(), portX, portY, 0, 0, portW, portH, portW, portH);

        // Box with fade alpha
        int borderCol = (alpha << 24) | 0xE6EAF5;
        int darkCol = (alpha << 24) | 0x1A1E2B;
        int bgA = Math.round(0xEE * ease);
        int bgOuter = (bgA << 24) | 0x2B3347;
        int bgInner = (bgA << 24) | 0x23293A;

        g.fill(boxX - 2, boxY - 2, boxX + boxW + 2, boxY + boxH + 2, borderCol);
        g.fill(boxX - 1, boxY - 1, boxX + boxW + 1, boxY + boxH + 1, darkCol);
        g.fill(boxX, boxY, boxX + boxW, boxY + boxH, bgOuter);
        g.fill(boxX + 2, boxY + 2, boxX + boxW - 2, boxY + boxH - 2, bgInner);

        // Speaker tab
        String speaker = line.speaker();
        int nameW = this.font.width(speaker) + 22;
        int nameH = 18;
        int nameX = boxX + 8;
        int nameY = boxY - nameH + 2;
        int tabFill = (alpha << 24) | (line.tabColor() & 0x00FFFFFF);
        int textCol = (alpha << 24) | 0xFFFFFF;
        g.fill(nameX - 1, nameY - 1, nameX + nameW + 1, nameY + nameH + 1, borderCol);
        g.fill(nameX, nameY, nameX + nameW, nameY + nameH, tabFill);
        g.text(this.font, speaker, nameX + 10, nameY + 5, textCol, true);

        // Text
        String full = line.text();
        String shown = full.substring(0, Math.min(visibleChars, full.length()));
        List<net.minecraft.util.FormattedCharSequence> wrapped =
                this.font.split(Component.literal(shown), boxW - 28);
        int textY = boxY + 14;
        int bodyCol = (alpha << 24) | 0xF2F4FA;
        for (var seq : wrapped) {
            g.text(this.font, seq, boxX + 14, textY, bodyCol, true);
            textY += 12;
        }
        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        super.mouseClicked(event, doubleClick);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    private void playVoiceForLine(int idx) {
        stopVoice();
        SoundEvent event = SushirpgSounds.sebastianDialogue(idx + 1);
        if (event == null) return;
        activeVoice = new SimpleSoundInstance(
            event.location(),
            SoundSource.VOICE,
            1.0f,
            1.0f,
            SoundInstance.createUnseededRandom(),
            false,
            0,
            SoundInstance.Attenuation.NONE,
            0.0,
            0.0,
            0.0,
            true
        );
        Minecraft.getInstance().getSoundManager().play(activeVoice);
    }

    private void stopVoice() {
        if (activeVoice != null) {
            Minecraft.getInstance().getSoundManager().stop(activeVoice);
            activeVoice = null;
        }
    }

    @Override
    public void removed() {
        stopVoice();
        if (savedMusicVolume >= 0.0f) {
            Minecraft.getInstance().options.getSoundSourceOptionInstance(SoundSource.MUSIC).set((double) savedMusicVolume);
            savedMusicVolume = -1.0f;
        }
        super.removed();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
