package com.sushifishpirate.sushirpg.client.item;

import com.sushifishpirate.sushirpg.item.RpgItemRarity;

public interface ItemEntityRarityAccessor {
    RpgItemRarity sushirpg$getRarity();
    void sushirpg$setRarity(RpgItemRarity rarity);
    float sushirpg$getGameTime();
    void sushirpg$setGameTime(float time);
}
