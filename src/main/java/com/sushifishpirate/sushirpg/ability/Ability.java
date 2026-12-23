package com.sushifishpirate.sushirpg.ability;

import com.sushifishpirate.sushirpg.rpgclass.RpgClass;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/**
 * Base interface / contract for all class skills and custom weapon abilities.
 */
public interface Ability {

    Identifier getId();

    String getName();

    String getDescription();

    int getManaCost();

    int getCooldownTicks();

    /**
     * Returns the class required to use this ability, or null if any class can use it.
     */
    default RpgClass requiredClass() {
        return null;
    }

    /**
     * Executes the ability on the server.
     * @param player the casting player
     * @return true if successfully executed (costs mana and triggers cooldown)
     */
    boolean execute(ServerPlayer player);
}
