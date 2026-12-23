package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server -> Client payload to trigger the Dungeon Boss Spawn Cutscene.
 */
public record StartDungeonCutscenePayload(
        double bossX,
        double bossY,
        double bossZ,
        String bossTitle,
        String tierName
) implements CustomPacketPayload {

    public static final Type<StartDungeonCutscenePayload> TYPE = new Type<>(Sushirpg.id("start_dungeon_cutscene"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StartDungeonCutscenePayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.DOUBLE, StartDungeonCutscenePayload::bossX,
                    ByteBufCodecs.DOUBLE, StartDungeonCutscenePayload::bossY,
                    ByteBufCodecs.DOUBLE, StartDungeonCutscenePayload::bossZ,
                    ByteBufCodecs.STRING_UTF8, StartDungeonCutscenePayload::bossTitle,
                    ByteBufCodecs.STRING_UTF8, StartDungeonCutscenePayload::tierName,
                    StartDungeonCutscenePayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
