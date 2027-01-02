package com.divineprotection.player;

import com.divineprotection.network.AcquisitionPayload;
import com.divineprotection.protection.DivineProtection;
import com.divineprotection.protection.ModProtections;
import com.divineprotection.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.network.PacketDistributor;

/** Tells a player that they received a protection: title, sound and chat line. */
public final class AcquisitionNotifier {
    public static void announce(ServerPlayer player, DivineProtection protection) {
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 80, 20));
        player.connection.send(new ClientboundSetSubtitleTextPacket(protection.displayName()));
        player.connection.send(new ClientboundSetTitleTextPacket(
                Component.translatable("notification.divineprotection.title")
                        .withStyle(ChatFormatting.LIGHT_PURPLE)));
        // Nearby players see and hear it too.
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(), sound(protection),
                SoundSource.PLAYERS, 1.0F, 1.0F);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player,
                new AcquisitionPayload(player.getId(), protection.id()));
        player.sendSystemMessage(Component.translatable("notification.divineprotection.chat",
                protection.displayName(), protection.description()));
    }

    private static SoundEvent sound(DivineProtection protection) {
        if (protection == ModProtections.PHOENIX.get()) {
            return ModSounds.PHOENIX_CRY.get();
        }
        return switch (protection.rarity()) {
            case MYTHICAL -> ModSounds.ACQUIRE_MYTHICAL.get();
            case LEGENDARY -> ModSounds.ACQUIRE_LEGENDARY.get();
            default -> ModSounds.ACQUIRE_REGULAR.get();
        };
    }

    private AcquisitionNotifier() {
    }
}
