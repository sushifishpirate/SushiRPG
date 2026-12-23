package com.sushifishpirate.sushirpg.armor;

import com.sushifishpirate.sushirpg.rpgclass.RpgClass;
import com.sushifishpirate.sushirpg.item.RpgItemRarity;
import net.minecraft.world.item.Item;

import java.util.List;

/**
 * Immutable definition of a single armor set.
 */
public record ArmorSetDefinition(
        String id,
        String displayName,
        RpgClass rpgClass,
        RpgItemRarity rarity,
        String armorType,
        String setBonus,
        List<String> loreLines,
        List<Item> pieces
) {
    public boolean contains(Item item) {
        return pieces.contains(item);
    }

    public int countEquipped(List<Item> equippedItems) {
        int count = 0;
        for (Item equipped : equippedItems) {
            if (pieces.contains(equipped)) count++;
        }
        return count;
    }

    public boolean isFullSet(List<Item> equippedItems) {
        return countEquipped(equippedItems) >= pieces.size() && !pieces.isEmpty();
    }
}
