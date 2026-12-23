package com.sushifishpirate.sushirpg.client.sound;

import com.sushifishpirate.sushirpg.sound.SushirpgSounds;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

/**
 * Plays custom instrumental music on the title screen / menus (when not in a world)
 * in an infinite random-order loop, with play/pause and skip controls.
 */
public final class TitleMusicManager {

    public static final String ARTIST = "sushifishpirate";

    public record Track(String key, String displayName) {}

    private static final List<Track> ALL_TRACKS = List.of(
        new Track("fluteytail", "Flutey Tail"),
        new Track("fluteytail_2", "Flutey Tail 2"),
        new Track("forgotten_soul", "Forgotten Soul"),
        new Track("remedy", "Remedy"),
        new Track("sinclair", "Sinclair"),
        new Track("tribal_falacy", "Tribal Falacy")
    );

    private static final Random RANDOM = new Random();
    private static final List<Track> playlist = new ArrayList<>();
    private static int currentIndex = -1;
    private static SoundInstance currentInstance = null;
    private static boolean paused = false;
    private static boolean wasInMenu = false;

    private TitleMusicManager() {
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        boolean inMenu = mc.level == null;

        if (!inMenu) {
            if (wasInMenu) {
                stopCurrent();
                wasInMenu = false;
            }
            return;
        }

        wasInMenu = true;

        if (paused) {
            return;
        }

        if (currentInstance == null || !mc.getSoundManager().isActive(currentInstance)) {
            playNext();
        }
    }

    public static void togglePause() {
        if (paused) {
            paused = false;
            if (currentIndex >= 0 && currentIndex < playlist.size()) {
                playTrack(playlist.get(currentIndex));
            } else {
                playNext();
            }
        } else {
            paused = true;
            stopCurrent();
        }
    }

    public static void next() {
        paused = false;
        playNext();
    }

    public static void previous() {
        paused = false;
        if (playlist.isEmpty()) {
            reshuffle(null);
            currentIndex = 0;
        } else if (currentIndex > 0) {
            currentIndex--;
        } else {
            currentIndex = playlist.size() - 1;
        }
        playTrack(playlist.get(currentIndex));
    }

    public static boolean isPaused() {
        return paused;
    }

    public static String getCurrentTrackName() {
        if (currentIndex >= 0 && currentIndex < playlist.size()) {
            return playlist.get(currentIndex).displayName();
        }
        return ALL_TRACKS.get(0).displayName();
    }

    private static void playNext() {
        Track last = (currentIndex >= 0 && currentIndex < playlist.size()) ? playlist.get(currentIndex) : null;
        currentIndex++;
        if (playlist.isEmpty() || currentIndex >= playlist.size()) {
            reshuffle(last);
            currentIndex = 0;
        }
        playTrack(playlist.get(currentIndex));
    }

    private static void reshuffle(Track avoidFirst) {
        playlist.clear();
        playlist.addAll(ALL_TRACKS);
        Collections.shuffle(playlist, RANDOM);
        if (avoidFirst != null && playlist.size() > 1 && playlist.get(0).equals(avoidFirst)) {
            Collections.swap(playlist, 0, 1 + RANDOM.nextInt(playlist.size() - 1));
        }
    }

    private static void playTrack(Track track) {
        stopCurrent();
        SoundEvent event = SushirpgSounds.titleMusic(track.key());
        if (event == null) {
            return;
        }
        currentInstance = new SimpleSoundInstance(
            event.location(),
            SoundSource.MUSIC,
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
        Minecraft.getInstance().getSoundManager().play(currentInstance);
    }

    private static void stopCurrent() {
        if (currentInstance != null) {
            Minecraft.getInstance().getSoundManager().stop(currentInstance);
            currentInstance = null;
        }
    }
}
