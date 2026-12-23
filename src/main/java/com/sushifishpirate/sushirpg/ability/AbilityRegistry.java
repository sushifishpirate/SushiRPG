package com.sushifishpirate.sushirpg.ability;

import com.sushifishpirate.sushirpg.Sushirpg;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.Identifier;

/**
 * Registry storing all registered abilities (both class skills and weapon skills).
 */
public final class AbilityRegistry {

    private static final Map<Identifier, Ability> ABILITIES = new ConcurrentHashMap<>();

    private AbilityRegistry() {}

    public static void register(Ability ability) {
        ABILITIES.put(ability.getId(), ability);
        Sushirpg.LOGGER.info("Registered ability: {} ({})", ability.getName(), ability.getId());
    }

    public static Ability get(Identifier id) {
        return ABILITIES.get(id);
    }

    public static Collection<Ability> getAll() {
        return ABILITIES.values();
    }
}
