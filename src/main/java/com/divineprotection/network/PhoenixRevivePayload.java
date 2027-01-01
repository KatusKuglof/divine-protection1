package com.divineprotection.network;

import com.divineprotection.DivineProtectionMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server to client: play the on-screen revival animation. */
public record PhoenixRevivePayload() implements CustomPacketPayload {
    public static final PhoenixRevivePayload INSTANCE = new PhoenixRevivePayload();
    public static final Type<PhoenixRevivePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(DivineProtectionMod.MOD_ID, "phoenix_revive"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PhoenixRevivePayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<PhoenixRevivePayload> type() {
        return TYPE;
    }
}
