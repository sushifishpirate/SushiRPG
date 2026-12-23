package com.sushifishpirate.sushirpg.client.intro;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.intro.IntroSequence;
import com.sushifishpirate.sushirpg.network.IntroFinishedPayload;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

/**
 * Client-side state machine for the introduction.
 *
 * Player input is blocked because the full-screen IntroScreen is open: Minecraft releases all
 * held keys and the mouse when a screen opens, and gives them back when it closes. Nothing global
 * is changed, so there is nothing to restore except closing the screen.
 *
 * Safety nets: duplicate start packets are ignored; if something else replaces the screen it is
 * reopened a limited number of times and then the intro is aborted; render errors, disconnects
 * and world unloads all clean up.
 */
public final class IntroManager {

    private static final int MAX_SCREEN_REOPENS = 10;
    /** Ticks after a skip during which further skips are ignored (stops a double-click skipping two lines). */
    private static final int SKIP_COOLDOWN_TICKS = 6;

    private static boolean active;
    private static boolean closingIntentionally;
    private static boolean abortRequested;
    private static boolean reopenRequested;
    private static int startDelay;
    private static int elapsedTicks;
    private static int nextLineIndex;
    private static int reopenCount;
    private static int skipCooldown;
    private static IntroScreen screen;
    private static NarrationManager narration;

    private IntroManager() {
    }

    public static int elapsedTicks() {
        return elapsedTicks;
    }

    public static boolean isActive() {
        return active;
    }

    /** Called when the server tells this client to play the intro. */
    public static void start(Minecraft mc) {
        // Intro disabled for now (kept intact for future use)
        if (true) return;
        if (active) {
            return; // duplicate packet or reconnect race: never play twice at once
        }
        active = true;
        closingIntentionally = false;
        abortRequested = false;
        reopenRequested = false;
        startDelay = IntroSequence.CLIENT_START_DELAY_TICKS;
        elapsedTicks = 0;
        nextLineIndex = 0;
        reopenCount = 0;
        skipCooldown = 0;
        narration = new NarrationManager();
        Sushirpg.LOGGER.info("Introduction starting.");
    }

    /**
     * Called from ClassSelectionScreen to immediately start the intro with ZERO delay.
     * This eliminates the gap where the player briefly sees the world between
     * class selection and the intro cinematic. The IntroScreen opens on this very frame.
     * If the server later sends a duplicate StartIntroPayload, it is harmlessly ignored
     * because {@code active} is already {@code true}.
     */
    public static void startImmediate(Minecraft mc) {
        // Intro disabled for now: close ClassSelectionScreen and return to the game
        if (true) {
            mc.gui.setScreen(null);
            return;
        }
        if (active) {
            return;
        }
        active = true;
        closingIntentionally = false;
        abortRequested = false;
        reopenRequested = false;
        startDelay = 0; // No delay!
        elapsedTicks = 0;
        nextLineIndex = 0;
        reopenCount = 0;
        skipCooldown = 0;
        narration = new NarrationManager();
        Sushirpg.LOGGER.info("Introduction starting immediately (from class selection).");
        openScreen(mc);
    }

    public static void tick(Minecraft mc) {
        if (!active) {
            return;
        }
        if (abortRequested) {
            abort(mc, "error or repeated screen interruption");
            return;
        }
        if (startDelay > 0) {
            startDelay--;
            if (startDelay == 0) {
                openScreen(mc);
            }
            return;
        }
        if (reopenRequested) {
            reopenRequested = false;
            reopenCount++;
            if (reopenCount > MAX_SCREEN_REOPENS) {
                abort(mc, "screen kept being replaced");
                return;
            }
            openScreen(mc);
        }

        elapsedTicks++;
        if (skipCooldown > 0) {
            skipCooldown--;
        }
        List<IntroSequence.ScheduledLine> schedule = IntroSequence.schedule();
        while (nextLineIndex < schedule.size() && schedule.get(nextLineIndex).startTick() <= elapsedTicks) {
            String narrationName = schedule.get(nextLineIndex).line().narration();
            if (narrationName != null) {
                narration.enqueue(narrationName);
            }
            nextLineIndex++;
        }
        narration.tick(mc);

        if (elapsedTicks >= IntroSequence.totalTicks()) {
            finish(mc);
        }
    }

    /**
     * Skips the entire intro immediately: jumps straight to the outro fade-out.
     */
    public static void skipAll(Minecraft mc) {
        if (!active || startDelay > 0 || screen == null) {
            return;
        }
        int outroStart = IntroSequence.totalTicks() - IntroSequence.OUTRO_TICKS;
        if (elapsedTicks >= outroStart) {
            return; // already fading out
        }
        narration.stopAll(mc);
        elapsedTicks = outroStart;
        nextLineIndex = IntroSequence.schedule().size();
        skipCooldown = SKIP_COOLDOWN_TICKS;
        Sushirpg.LOGGER.info("Skipped entire intro to outro (tick {}).", outroStart);
    }

    /**
     * Skips to the next line of dialogue: cuts the current narration and jumps the timeline to the
     * start of the next line. Skipping the last line jumps to the fade-out into the world.
     */
    public static void skip(Minecraft mc) {
        if (!active || startDelay > 0 || screen == null || skipCooldown > 0) {
            Sushirpg.LOGGER.info("Skip ignored (active={}, startDelay={}, screenOpen={}, cooldown={}).",
                    active, startDelay, screen != null, skipCooldown);
            return;
        }
        int outroStart = IntroSequence.totalTicks() - IntroSequence.OUTRO_TICKS;
        if (elapsedTicks >= outroStart) {
            return; // already fading out
        }
        List<IntroSequence.ScheduledLine> schedule = IntroSequence.schedule();
        int targetTick = outroStart;
        int targetIndex = schedule.size();
        for (int i = 0; i < schedule.size(); i++) {
            if (schedule.get(i).startTick() > elapsedTicks) {
                targetTick = schedule.get(i).startTick();
                targetIndex = i;
                break;
            }
        }
        narration.stopAll(mc);
        elapsedTicks = targetTick;
        nextLineIndex = targetIndex;
        skipCooldown = SKIP_COOLDOWN_TICKS;
        Sushirpg.LOGGER.info("Skipped to tick {} (line index {}).", targetTick, targetIndex);
    }

    private static void openScreen(Minecraft mc) {
        closingIntentionally = false;
        screen = new IntroScreen();
        mc.gui.setScreen(screen);
    }

    /** Called by IntroScreen when Minecraft removes it. */
    static void onScreenRemoved(IntroScreen removed) {
        if (active && !closingIntentionally && removed == screen) {
            reopenRequested = true;
        }
    }

    /** Called by IntroScreen if rendering throws, so a bug cannot trap the player. */
    static void requestAbort() {
        abortRequested = true;
    }

    private static void finish(Minecraft mc) {
        Sushirpg.LOGGER.info("Introduction finished.");
        ClientPlayNetworking.send(new IntroFinishedPayload());
        closeAndCleanUp(mc);
    }

    private static void abort(Minecraft mc, String reason) {
        Sushirpg.LOGGER.warn("Introduction aborted: {}", reason);
        closeAndCleanUp(mc);
    }

    private static void closeAndCleanUp(Minecraft mc) {
        closingIntentionally = true;
        mc.gui.setScreen(null);
        reset(mc);
    }

    /** Stops audio and clears all state. Also used on disconnect / world unload. */
    public static void reset(Minecraft mc) {
        if (narration != null) {
            narration.stopAll(mc);
        }
        narration = null;
        screen = null;
        active = false;
        closingIntentionally = false;
        abortRequested = false;
        reopenRequested = false;
        startDelay = 0;
        elapsedTicks = 0;
        nextLineIndex = 0;
        skipCooldown = 0;
    }
}
