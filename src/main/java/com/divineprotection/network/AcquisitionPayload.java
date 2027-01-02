package com.divineprotection.network;

import com.divineprotection.DivineProtectionMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server to client: play the acquisition animation around this entity. */
public record AcquisitionPayload(int entityId, ResourceLocation protection) implements CustomPacketPayload {
    public static final Type<AcquisitionPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(DivineProtectionMod.MOD_ID, "acquisition"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AcquisitionPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, AcquisitionPayload::entityId,
                    ResourceLocation.STREAM_CODEC, AcquisitionPayload::protection, AcquisitionPayload::new);

    @Override
    public Type<AcquisitionPayload> type() {
        return TYPE;
    }
}
