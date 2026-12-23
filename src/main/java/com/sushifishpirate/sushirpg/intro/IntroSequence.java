package com.sushifishpirate.sushirpg.intro;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The cinematic introduction timeline: scenes, text, narration names, and visual mood backdrops.
 * Pure data and math, no Minecraft-specific classes, so the server can compute the timeline too.
 */
public final class IntroSequence {

    /** Pacing multiplier (1.0 = true 1:1 real-time voice sync). */
    public static final float SPEED_MULTIPLIER = 1.0f;

    public static final int CLIENT_START_DELAY_TICKS = 20;
    public static final int FADE_IN_TICKS = scaleTicks(30);
    public static final int OUTRO_TICKS = scaleTicks(50);

    /** A line with its absolute start tick on the intro timeline. */
    public record ScheduledLine(int startTick, IntroLine line) {
    }

    private static final List<IntroScene> RAW_SCENES = List.of(
            // Scene 1: The Void / Fallen Soul (voice: 4.20s ≈ 84 ticks)
            new IntroScene("void", 110,
                    new Backdrop(0.02f, 0.06f, 10, 8, 24),
                    new Backdrop(0.08f, 0.16f, 22, 16, 46),
                    List.of(
                            new IntroLine("Your mortal journey has ended in silence...", IntroLineStyle.NORMAL, 15, 90, "scene1_void")
                    )
            ),

            // Scene 2: Rebirth / Divine Spark (line A: 6.00s ≈ 120 ticks, line B: 7.00s ≈ 140 ticks)
            new IntroScene("rebirth", 290,
                    new Backdrop(0.12f, 0.24f, 32, 26, 52),
                    new Backdrop(0.42f, 0.68f, 80, 58, 24),
                    List.of(
                            new IntroLine("Yet deep within the void, an ancient light stirs.", IntroLineStyle.NORMAL, 10, 125, "scene2_rebirth_a"),
                            new IntroLine("Death was not your end. You have been granted a second life.", IntroLineStyle.NORMAL, 140, 145, "scene2_rebirth_b")
                    )
            ),

            // Scene 3: The Realm Title Card
            new IntroScene("new_world", 160,
                    new Backdrop(0.48f, 0.65f, 22, 48, 85),
                    new Backdrop(0.56f, 0.72f, 28, 62, 98),
                    List.of(
                            new IntroLine("LEGENDS ISLE", IntroLineStyle.TITLE, 10, 145, null),
                            new IntroLine("✦ PROLOGUE : THE CHOSEN SOUL ✦", IntroLineStyle.SUBTITLE, 28, 128, null)
                    )
            ),

            // Scene 4: Trials & Peril (line 1: 7.90s ≈ 158 ticks, line 2: 7.60s ≈ 152 ticks, line 3: 6.50s ≈ 130 ticks)
            new IntroScene("destiny", 480,
                    new Backdrop(0.46f, 0.52f, 68, 24, 18),
                    new Backdrop(0.36f, 0.42f, 52, 18, 14),
                    List.of(
                            new IntroLine("Darkness encroaches upon the land, and perilous monsters stalk the shadows.", IntroLineStyle.NORMAL, 10, 160, "scene4_journey"),
                            new IntroLine("Hone your strength. Slay fearsome foes and ascend in power.", IntroLineStyle.NORMAL, 175, 155, "scene4_experience"),
                            new IntroLine("Unearth legendary weapons and forge unbreakable armor.", IntroLineStyle.NORMAL, 335, 135, "scene4_gear")
                    )
            ),

            // Scene 5: Prophecy & Call to Adventure (line 1: 5.10s ≈ 102 ticks, line 2: 6.40s ≈ 128 ticks)
            new IntroScene("warning", 260,
                    new Backdrop(0.38f, 0.46f, 32, 24, 58),
                    new Backdrop(0.14f, 0.20f, 14, 10, 28),
                    List.of(
                            new IntroLine("Your story has yet to be carved into history.", IntroLineStyle.NORMAL, 10, 105, "scene5_legend"),
                            new IntroLine("Rise now, champion... and conquer your destiny.", IntroLineStyle.NORMAL, 120, 135, "scene5_warning")
                    )
            )
    );

    private static final List<IntroScene> SCENES = scaleScenes(RAW_SCENES);
    private static final List<ScheduledLine> SCHEDULE = buildSchedule();
    private static final int TOTAL_TICKS = FADE_IN_TICKS + scenesDuration() + OUTRO_TICKS;

    private IntroSequence() {
    }

    public static int scaleTicks(int ticks) {
        return Math.max(1, Math.round(ticks / SPEED_MULTIPLIER));
    }

    private static List<IntroScene> scaleScenes(List<IntroScene> raw) {
        List<IntroScene> result = new ArrayList<>();
        for (IntroScene scene : raw) {
            List<IntroLine> lines = new ArrayList<>();
            for (IntroLine line : scene.lines()) {
                lines.add(new IntroLine(line.text(), line.style(),
                        scaleTicks(line.delayTicks()), scaleTicks(line.durationTicks()), line.narration()));
            }
            result.add(new IntroScene(scene.name(), scaleTicks(scene.durationTicks()),
                    scene.from(), scene.to(), List.copyOf(lines)));
        }
        return List.copyOf(result);
    }

    private static int scenesDuration() {
        int sum = 0;
        for (IntroScene scene : SCENES) {
            sum += scene.durationTicks();
        }
        return sum;
    }

    private static List<ScheduledLine> buildSchedule() {
        List<ScheduledLine> result = new ArrayList<>();
        int sceneStart = FADE_IN_TICKS;
        for (IntroScene scene : SCENES) {
            for (IntroLine line : scene.lines()) {
                result.add(new ScheduledLine(sceneStart + line.delayTicks(), line));
            }
            sceneStart += scene.durationTicks();
        }
        result.sort((a, b) -> Integer.compare(a.startTick(), b.startTick()));
        return List.copyOf(result);
    }

    public static int totalTicks() {
        return TOTAL_TICKS;
    }

    public static List<ScheduledLine> schedule() {
        return SCHEDULE;
    }

    public static Set<String> narrationNames() {
        Set<String> names = new LinkedHashSet<>();
        for (ScheduledLine scheduled : SCHEDULE) {
            if (scheduled.line().narration() != null) {
                names.add(scheduled.line().narration());
            }
        }
        return names;
    }

    public static float overlayAlpha(float tick) {
        float alpha = 1.0f;
        if (tick < FADE_IN_TICKS) {
            alpha = tick / FADE_IN_TICKS;
        } else if (tick > TOTAL_TICKS - OUTRO_TICKS) {
            alpha = (TOTAL_TICKS - tick) / OUTRO_TICKS;
        }
        return smooth(alpha);
    }

    public static List<IntroScene> scenes() {
        return SCENES;
    }

    public static IntroScene sceneAt(float tick) {
        float local = tick - FADE_IN_TICKS;
        if (local <= 0) return SCENES.get(0);
        for (IntroScene scene : SCENES) {
            if (local < scene.durationTicks()) {
                return scene;
            }
            local -= scene.durationTicks();
        }
        return SCENES.get(SCENES.size() - 1);
    }

    public static float sceneProgress(float tick) {
        float local = tick - FADE_IN_TICKS;
        if (local <= 0) return 0f;
        for (IntroScene scene : SCENES) {
            if (local < scene.durationTicks()) {
                return local / (float) scene.durationTicks();
            }
            local -= scene.durationTicks();
        }
        return 1f;
    }

    public static Backdrop backdropAt(float tick) {
        float local = tick - FADE_IN_TICKS;
        if (local <= 0) {
            return SCENES.get(0).from();
        }
        for (IntroScene scene : SCENES) {
            if (local < scene.durationTicks()) {
                return Backdrop.lerp(scene.from(), scene.to(), smooth(local / scene.durationTicks()));
            }
            local -= scene.durationTicks();
        }
        return SCENES.get(SCENES.size() - 1).to();
    }

    public static float lineAlpha(IntroLine line, float age) {
        float fade = line.fadeTicks();
        float in = age / fade;
        float out = (line.durationTicks() - age) / fade;
        return smooth(Math.min(in, out));
    }

    public static float smooth(float x) {
        float c = Math.max(0f, Math.min(1f, x));
        return c * c * (3f - 2f * c);
    }
}
