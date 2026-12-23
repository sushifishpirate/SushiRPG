package com.sushifishpirate.sushirpg.mixin.client;

import com.sushifishpirate.sushirpg.client.item.ItemEntityRarityAccessor;
import com.sushifishpirate.sushirpg.item.RpgItemRarity;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
public class ItemEntityRenderStateMixin implements ItemEntityRarityAccessor {

    @Unique
    private RpgItemRarity sushirpg$rarity = RpgItemRarity.COMMON;
    @Unique
    private float sushirpg$gameTime = 0f;

    @Override
    public RpgItemRarity sushirpg$getRarity() {
        return sushirpg$rarity;
    }

    @Override
    public void sushirpg$setRarity(RpgItemRarity rarity) {
        this.sushirpg$rarity = rarity;
    }

    @Override
    public float sushirpg$getGameTime() {
        return sushirpg$gameTime;
    }

    @Override
    public void sushirpg$setGameTime(float time) {
        this.sushirpg$gameTime = time;
    }
}
