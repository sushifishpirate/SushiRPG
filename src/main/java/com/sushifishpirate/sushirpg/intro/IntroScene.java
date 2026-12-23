package com.sushifishpirate.sushirpg.intro;

import java.util.List;

/** One scene: a duration, a background that drifts from one look to another, and its lines. */
public record IntroScene(String name, int durationTicks, Backdrop from, Backdrop to, List<IntroLine> lines) {
}
