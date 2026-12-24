package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record StartMonsterCampCutscenePayload() implements CustomPacketPayload {

    public static final Type<StartMonsterCampCutscenePayload> TYPE =
            new Type<>(Sushirpg.id("start_monster_camp_cutscene"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StartMonsterCampCutscenePayload> CODEC =
            StreamCodec.unit(new StartMonsterCampCutscenePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
