package com.divineprotection.network;

import com.divineprotection.DivineProtectionMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client to server: select an active ability and optionally use it. The server validates both. */
public record AbilityActionPayload(ResourceLocation protection, boolean activate) implements CustomPacketPayload {
    public static final Type<AbilityActionPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(DivineProtectionMod.MOD_ID, "ability_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AbilityActionPayload> STREAM_CODEC =
            StreamCodec.composite(ResourceLocation.STREAM_CODEC, AbilityActionPayload::protection,
                    ByteBufCodecs.BOOL, AbilityActionPayload::activate, AbilityActionPayload::new);

    @Override
    public Type<AbilityActionPayload> type() {
        return TYPE;
    }
}
