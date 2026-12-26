package com.sushifishpirate.sushirpg.client.npc;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.network.FinishAdamDialoguePayload;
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
 * Unskippable, auto-advancing RPG Dialogue Box for Adam with portrait sprite,
 * voiced audio lines 1-9, and automatic music volume ducking.
 */
public class AdamDialogueScreen extends Screen {

    private static final Identifier PORTRAIT = Sushirpg.id("textures/gui/adam_portrait.png");

    private static final List<String> QUEST1_LINES = List.of(
        "Ah... you've finally awakened.",
        "I'm sure you have questions. But first, you need to understand what happened here.",
        "Once, this land was home to the great Kingdom of Valehart. A kingdom of prosperity, strength, and peace.",
        "But that peace did not last.",
        "A great force descended upon the kingdom, leaving nothing but ruins, death, and despair in its wake.",
        "Valehart fell. Its people scattered. And whatever caused its destruction... remains a mystery.",
        "You may not remember how you got here, but perhaps there's a reason you've survived.",
        "Come. There's much you need to learn, and this place isn't safe for someone who knows nothing of the world.",
        "Follow me. I'll help you get started."
    );

    private static final List<String> QUEST2_STAGE1_LINES = List.of(
        "Well, look at you! Not bad at all.",
        "Sebastian certainly knows how to take care of newcomers. Free gear! Can't complain about that, can you?",
        "Anyway, there's something important you should know.",
        "The destruction of Valehart wasn't the end of everything. Not all of the kingdom was lost.",
        "Some settlements and outposts managed to survive the destruction.",
        "The survivors are doing everything they can to rebuild what was lost. It's slow, but we're making progress.",
        "However, we've got a problem.",
        "Some of our food gatherers recently reported seeing strange camps scattered around the nearby wilderness.",
        "At first, we thought they belonged to other survivors... but they weren't human.",
        "They've spotted monsters roaming the area, setting up camps dangerously close to our settlements.",
        "We don't know how many there are or what they're planning, but we can't afford to take any chances.",
        "If we leave them alone, they could eventually threaten our villagers and everything we're trying to rebuild.",
        "We need to investigate these camps before it's too late.",
        "Come on. I'll show you where they were spotted.",
        "Stay close. It's not exactly the safest place around here."
    );

    public static final List<String> QUEST2_STAGE2_LINES = List.of(
        "There... that's the place.",
        "Just as the gatherers described. Definitely not human.",
        "Before you head in, take this. It's a small health potion. You might need it out there.",
        "I'll stay back here. I don't want to get in your way.",
        "You're equipped now, so let's see what you can do.",
        "Be careful out there. I'll be waiting for you."
    );

    public static final List<String> QUEST2_STAGE3_LINES = List.of(
        "You're back! I was starting to wonder how things were going.",
        "Looks like you've taken care of them. Good work!",
        "The villagers should be able to gather food without worrying about those creatures now.",
        "It's a relief, honestly. We've already lost enough.",
        "Every little victory brings us one step closer to rebuilding Valehart.",
        "Come on. Let's head back. You've earned yourself a little rest."
    );

    private final List<String> lines;
    private final int voiceOffset;
    private final int stage;
    private int currentLine = 0;
    private int visibleChars = 0;
    private int waitTicksAfterVoice = 0;
    private int lineElapsedTicks = 0;
    private SoundInstance activeVoice = null;
    private float savedMusicVolume = -1.0f;

    public AdamDialogueScreen() {
        this(false);
    }

    public AdamDialogueScreen(boolean isQuest2Stage1) {
        this(isQuest2Stage1 ? 1 : 0);
    }

    public AdamDialogueScreen(int stage) {
        super(Component.literal("Adam"));
        this.stage = stage;
        switch (stage) {
            case 1 -> {
                this.lines = QUEST2_STAGE1_LINES;
                this.voiceOffset = 10;
            }
            case 2 -> {
                this.lines = QUEST2_STAGE2_LINES;
                this.voiceOffset = 25;
            }
            case 3 -> {
                this.lines = QUEST2_STAGE3_LINES;
                this.voiceOffset = 31;
            }
            default -> {
                this.lines = QUEST1_LINES;
                this.voiceOffset = 1;
            }
        }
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
        playVoiceForLine(currentLine);
    }

    private void skipOneLine() {
        waitTicksAfterVoice = 0;
        if (currentLine + 1 < lines.size()) {
            currentLine++;
            visibleChars = 0;
            lineElapsedTicks = 0;
            playVoiceForLine(currentLine);
        } else {
            stopVoice();
            if (this.stage == 0) {
                ClientPlayNetworking.send(new FinishAdamDialoguePayload());
            } else if (this.stage == 1) {
                ClientPlayNetworking.send(new com.sushifishpirate.sushirpg.network.FinishAdamQuest2Stage1Payload());
            } else if (this.stage == 3) {
                ClientPlayNetworking.send(new com.sushifishpirate.sushirpg.network.FinishAdamQuest2Stage3Payload());
            }
            this.onClose();
        }
    }

    @Override
    public void tick() {
        super.tick();
        lineElapsedTicks++;
        String full = lines.get(currentLine);
        if (visibleChars < full.length()) {
            visibleChars = Math.min(full.length(), visibleChars + 2);
        }

        Minecraft mc = Minecraft.getInstance();
        boolean voicePlaying = activeVoice != null && mc.getSoundManager().isActive(activeVoice);
        if (!voicePlaying && visibleChars >= full.length()) {
            waitTicksAfterVoice++;
            if (waitTicksAfterVoice >= 10) {
                waitTicksAfterVoice = 0;
                if (currentLine + 1 < lines.size()) {
                    currentLine++;
                    visibleChars = 0;
                    lineElapsedTicks = 0;
                    playVoiceForLine(currentLine);
                } else {
                    stopVoice();
                    if (this.stage == 0) {
                        ClientPlayNetworking.send(new FinishAdamDialoguePayload());
                    } else if (this.stage == 1) {
                        ClientPlayNetworking.send(new com.sushifishpirate.sushirpg.network.FinishAdamQuest2Stage1Payload());
                    } else if (this.stage == 3) {
                        ClientPlayNetworking.send(new com.sushifishpirate.sushirpg.network.FinishAdamQuest2Stage3Payload());
                    }
                    this.onClose();
                }
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int boxW = Math.min(this.width - 140, 420);
        int boxH = 74;
        int boxX = (this.width - boxW) / 2 + 28;
        int boxY = this.height - boxH - 28;

        // Character portrait sprite on the left of the dialogue box
        int portW = 84;
        int portH = 77;
        int portX = boxX - portW - 8;
        int portY = boxY + boxH - portH;
        g.blit(RenderPipelines.GUI_TEXTURED, PORTRAIT, portX, portY, 0, 0, portW, portH, portW, portH);

        // Outer border (white/silver) + inner dark border + slate RPG background
        g.fill(boxX - 2, boxY - 2, boxX + boxW + 2, boxY + boxH + 2, 0xFFE6EAF5);
        g.fill(boxX - 1, boxY - 1, boxX + boxW + 1, boxY + boxH + 1, 0xFF1A1E2B);
        g.fill(boxX, boxY, boxX + boxW, boxY + boxH, 0xEE2B3347);
        g.fill(boxX + 2, boxY + 2, boxX + boxW - 2, boxY + boxH - 2, 0xEE23293A);

        // Speaker nameplate tab at top-left
        String speaker = "Adam";
        int nameW = this.font.width(speaker) + 22;
        int nameH = 18;
        int nameX = boxX + 8;
        int nameY = boxY - nameH + 2;
        g.fill(nameX - 1, nameY - 1, nameX + nameW + 1, nameY + nameH + 1, 0xFFE6EAF5);
        g.fill(nameX, nameY, nameX + nameW, nameY + nameH, 0xFF6B4C3B);
        g.text(this.font, speaker, nameX + 10, nameY + 5, 0xFFFFFFFF, true);

        // Dialogue text (word-wrapped)
        String full = lines.get(currentLine);
        String shown = full.substring(0, Math.min(visibleChars, full.length()));
        List<net.minecraft.util.FormattedCharSequence> wrapped =
                this.font.split(Component.literal(shown), boxW - 28);
        int textY = boxY + 14;
        for (var seq : wrapped) {
            g.text(this.font, seq, boxX + 14, textY, 0xFFF2F4FA, true);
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
        // Block skipping via keys
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    private void playVoiceForLine(int idx) {
        stopVoice();
        SoundEvent event = SushirpgSounds.adamDialogue(idx + voiceOffset);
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
