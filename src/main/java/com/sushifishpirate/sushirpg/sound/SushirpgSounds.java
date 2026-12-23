package com.sushifishpirate.sushirpg.sound;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.intro.IntroSequence;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/**
 * Registers one sound event per narration line.
 * Event id:  sushirpg:narration.<name>   (mapped to the OGG in assets/sushirpg/sounds.json)
 * File:      assets/sushirpg/sounds/narration/<name>.ogg
 */
public final class SushirpgSounds {

    private static final Map<String, SoundEvent> NARRATION = new LinkedHashMap<>();
    private static final Map<String, SoundEvent> TITLE_MUSIC = new LinkedHashMap<>();
    private static final Map<Integer, SoundEvent> ADAM_DIALOGUE = new LinkedHashMap<>();
    private static final Map<Integer, SoundEvent> SEBASTIAN_DIALOGUE = new LinkedHashMap<>();

    public static final String[] TITLE_MUSIC_KEYS = {
        "fluteytail",
        "fluteytail_2",
        "forgotten_soul",
        "remedy",
        "sinclair",
        "tribal_falacy"
    };

    private SushirpgSounds() {
    }

    public static void register() {
        for (String name : IntroSequence.narrationNames()) {
            Identifier id = Sushirpg.id("narration." + name);
            SoundEvent event = Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
            NARRATION.put(name, event);
        }
        for (String key : TITLE_MUSIC_KEYS) {
            Identifier id = Sushirpg.id("music.title." + key);
            SoundEvent event = Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
            TITLE_MUSIC.put(key, event);
        }
        for (int i = 1; i <= 24; i++) {
            Identifier id = Sushirpg.id("dialogue.adam." + i);
            SoundEvent event = Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
            ADAM_DIALOGUE.put(i, event);
        }
        for (int i = 1; i <= 7; i++) {
            Identifier id = Sushirpg.id("dialogue.sebastian." + i);
            SoundEvent event = Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
            SEBASTIAN_DIALOGUE.put(i, event);
        }
    }

    /** Returns the sound event for a narration line name, or null if unknown. */
    public static SoundEvent narration(String name) {
        return NARRATION.get(name);
    }

    /** Returns the sound event for a title music track key, or null if unknown. */
    public static SoundEvent titleMusic(String key) {
        return TITLE_MUSIC.get(key);
    }

    /** Returns the sound event for Adam's dialogue line (1..9), or null if unknown. */
    public static SoundEvent adamDialogue(int index) {
        return ADAM_DIALOGUE.get(index);
    }

    /** Returns the sound event for Sebastian's dialogue line (1..7), or null if unknown. */
    public static SoundEvent sebastianDialogue(int index) {
        return SEBASTIAN_DIALOGUE.get(index);
    }
}
