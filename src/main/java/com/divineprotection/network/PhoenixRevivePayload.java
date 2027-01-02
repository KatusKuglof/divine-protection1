package com.divineprotection.network;

import com.divineprotection.DivineProtectionMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server to client: the entity with this ID was just revived by the Phoenix. */
public record PhoenixRevivePayload(int entityId) implements CustomPacketPayload {
    public static final Type<PhoenixRevivePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(DivineProtectionMod.MOD_ID, "phoenix_revive"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PhoenixRevivePayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, PhoenixRevivePayload::entityId, PhoenixRevivePayload::new);

    @Override
    public Type<PhoenixRevivePayload> type() {
        return TYPE;
    }
}
