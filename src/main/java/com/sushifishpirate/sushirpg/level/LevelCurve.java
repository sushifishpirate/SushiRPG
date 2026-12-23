package com.sushifishpirate.sushirpg.level;

/**
 * Mathematical curve governing level requirements.
 *
 * Rules:
 * - Base XP needed to reach Level 1 from Level 0 is 26.
 * - Each subsequent level requires: (previous required XP) * 1.5
 *   Level 1: 26 XP
 *   Level 2: 39 XP
 *   Level 3: 59 XP
 *   etc.
 * - Max level cap is configurable (currently capped at 100).
 */
public final class LevelCurve {

    public static final long BASE_XP = 26L;
    public static final double MULTIPLIER = 1.5;
    public static final int MAX_LEVEL_CAP = 100;

    private LevelCurve() {
    }

    /**
     * Calculates the XP needed to advance to the target level.
     * @param targetLevel the level being reached (1 for Level 1, 2 for Level 2, etc.)
     * @return required XP to complete this level
     */
    public static long requiredXpForTargetLevel(int targetLevel) {
        if (targetLevel <= 1) {
            return BASE_XP;
        }
        return Math.round(BASE_XP * Math.pow(MULTIPLIER, targetLevel - 1));
    }
}
