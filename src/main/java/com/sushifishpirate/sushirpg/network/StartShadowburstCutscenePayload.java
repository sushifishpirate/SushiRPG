package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server -> Client payload to trigger the Shadowburst third-person orbit cutscene.
 */
public record StartShadowburstCutscenePayload(int playerId) implements CustomPacketPayload {

    public static final Type<StartShadowburstCutscenePayload> TYPE = new Type<>(Sushirpg.id("start_shadowburst_cutscene"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StartShadowburstCutscenePayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT, StartShadowburstCutscenePayload::playerId,
                    StartShadowburstCutscenePayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
