package com.divineprotection.network;

import com.divineprotection.DivineProtectionMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server to client: show a message in the middle of the screen, wrapped if it is long. */
public record ScreenMessagePayload(Component message) implements CustomPacketPayload {
    public static final Type<ScreenMessagePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(DivineProtectionMod.MOD_ID, "screen_message"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ScreenMessagePayload> STREAM_CODEC =
            StreamCodec.composite(ComponentSerialization.STREAM_CODEC, ScreenMessagePayload::message,
                    ScreenMessagePayload::new);

    @Override
    public Type<ScreenMessagePayload> type() {
        return TYPE;
    }
}
