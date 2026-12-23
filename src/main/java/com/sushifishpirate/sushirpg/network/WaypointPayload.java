package com.sushifishpirate.sushirpg.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.Optional;

/**
 * Payload sent to sync the target location for wayfinding navigation (e.g. Village quest).
 */
public record WaypointPayload(Optional<BlockPos> targetPos) implements CustomPacketPayload {

    public static final Type<WaypointPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("sushirpg", "waypoint"));

    public static final StreamCodec<FriendlyByteBuf, WaypointPayload> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public WaypointPayload decode(FriendlyByteBuf buf) {
                    boolean hasTarget = buf.readBoolean();
                    if (hasTarget) {
                        return new WaypointPayload(Optional.of(buf.readBlockPos()));
                    } else {
                        return new WaypointPayload(Optional.empty());
                    }
                }

                @Override
                public void encode(FriendlyByteBuf buf, WaypointPayload payload) {
                    if (payload.targetPos().isPresent()) {
                        buf.writeBoolean(true);
                        buf.writeBlockPos(payload.targetPos().get());
                    } else {
                        buf.writeBoolean(false);
                    }
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
