package com.sushifishpirate.sushirpg.client.intro;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.sound.SushirpgSounds;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/**
 * Plays narration lines one at a time, in order, never overlapping.
 * A line whose OGG file is missing is skipped with one log warning; the cutscene carries on with text only.
 */
public final class NarrationManager {

    /** The sound engine needs a moment to start a sound, so do not check "finished" immediately. */
    private static final int MIN_TICKS_BEFORE_FINISH_CHECK = 10;

    private final Deque<String> queue = new ArrayDeque<>();
    private final Set<String> warnedMissing = new HashSet<>();
    private SoundInstance current;
    private int currentAge;

    public void enqueue(String narrationName) {
        queue.add(narrationName);
    }

    public void tick(Minecraft mc) {
        if (current != null) {
            currentAge++;
            if (currentAge > MIN_TICKS_BEFORE_FINISH_CHECK && !mc.getSoundManager().isActive(current)) {
                current = null;
            }
        }
        while (current == null && !queue.isEmpty()) {
            playNext(mc);
        }
    }

    private void playNext(Minecraft mc) {
        String name = queue.poll();
        SoundEvent event = SushirpgSounds.narration(name);
        Identifier file = Sushirpg.id("sounds/narration/" + name + ".ogg");
        if (event == null || mc.getResourceManager().getResource(file).isEmpty()) {
            if (warnedMissing.add(name)) {
                Sushirpg.LOGGER.warn("Narration file missing: {} (continuing with text only).", file);
            }
            return;
        }
        current = SimpleSoundInstance.forUI(event, 1.0f, 1.0f);
        currentAge = 0;
        mc.getSoundManager().play(current);
    }

    public void stopAll(Minecraft mc) {
        queue.clear();
        if (current != null) {
            mc.getSoundManager().stop(current);
            current = null;
        }
    }
}
