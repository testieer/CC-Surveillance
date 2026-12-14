package com.ccsurveillance;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SurveillanceActionPayload(BlockPos pos, int action, String text, float value) implements CustomPacketPayload {
    public static final Type<SurveillanceActionPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(CCSurveillance.MOD_ID, "block_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SurveillanceActionPayload> STREAM_CODEC =
            StreamCodec.composite(BlockPos.STREAM_CODEC, SurveillanceActionPayload::pos,
                    ByteBufCodecs.VAR_INT, SurveillanceActionPayload::action,
                    ByteBufCodecs.STRING_UTF8, SurveillanceActionPayload::text,
                    ByteBufCodecs.FLOAT, SurveillanceActionPayload::value,
                    SurveillanceActionPayload::new);
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
