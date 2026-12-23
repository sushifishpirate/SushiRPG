package com.sushifishpirate.sushirpg.weapon;

import com.sushifishpirate.sushirpg.armor.ArmorStats;
import com.sushifishpirate.sushirpg.item.ClassItemCategory;
import com.sushifishpirate.sushirpg.item.RpgItemRarity;
import com.sushifishpirate.sushirpg.rpgclass.RpgClass;
import net.minecraft.world.item.Item;

import java.util.List;

/**
 * Immutable definition of a weapon: class, category, stats, damage, attack speed, and flavor lore.
 */
public record WeaponDefinition(
        String id,
        String displayName,
        RpgClass rpgClass,
        ClassItemCategory category,
        RpgItemRarity rarity,
        double damage,
        double attackSpeed,
        int durability,
        ArmorStats stats,
        List<String> loreLines,
        Item item
) {
}
