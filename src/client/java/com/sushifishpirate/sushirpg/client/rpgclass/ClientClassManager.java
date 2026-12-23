package com.sushifishpirate.sushirpg.client.rpgclass;

import com.sushifishpirate.sushirpg.rpgclass.RpgClass;

/**
 * Tracks the current client player's chosen RPG class for UI and input handling.
 */
public final class ClientClassManager {

    private static volatile RpgClass currentClass = null;

    private ClientClassManager() {}

    public static void setClass(RpgClass rpgClass) {
        currentClass = rpgClass;
    }

    public static RpgClass getCurrentClass() {
        return currentClass;
    }

    public static boolean isClass(RpgClass rpgClass) {
        return currentClass != null && currentClass == rpgClass;
    }

    public static boolean isAssassin() {
        return isClass(RpgClass.ASSASSIN);
    }
}
