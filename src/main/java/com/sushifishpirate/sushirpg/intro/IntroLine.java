package com.sushifishpirate.sushirpg.intro;

/**
 * One timed line of text, optionally with narration.
 *
 * @param delayTicks    ticks after the scene starts when the line begins to fade in
 * @param durationTicks total ticks the line is on screen (including fade in and fade out)
 * @param narration     narration file name without extension (null = silent)
 */
public record IntroLine(String text, IntroLineStyle style, int delayTicks, int durationTicks, String narration) {

    public int fadeTicks() {
        return IntroSequence.scaleTicks(style == IntroLineStyle.TITLE ? 30 : 20);
    }
}
