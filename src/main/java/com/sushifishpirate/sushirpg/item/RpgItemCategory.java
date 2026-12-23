package com.sushifishpirate.sushirpg.item;

/**
 * Item category tags displayed alongside rarity in tooltips.
 * e.g. "RARE ARMOR", "COMMON FOOD", "LEGENDARY WEAPON"
 */
public enum RpgItemCategory {
    WEAPON,
    ARMOR,
    TOOL,
    FOOD,
    BLOCK,
    ITEM,
    DECORATION,
    CURRENCY,
    ACCESSORY,
    COSMETIC,
    FURNITURE,
    HAT,
    PET,
    OTHER;

    public String displayName() {
        return name();
    }
}
