package com.divineprotection.player;

import com.divineprotection.protection.DivineProtection;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/** Tells a player that they received a protection: title, sound and chat line. */
public final class AcquisitionNotifier {
    public static void announce(ServerPlayer player, DivineProtection protection) {
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 80, 20));
        player.connection.send(new ClientboundSetSubtitleTextPacket(protection.displayName()));
        player.connection.send(new ClientboundSetTitleTextPacket(
                Component.translatable("notification.divineprotection.title")
                        .withStyle(ChatFormatting.LIGHT_PURPLE)));
        player.playNotifySound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.sendSystemMessage(Component.translatable("notification.divineprotection.chat",
                protection.displayName(), protection.description()));
    }

    private AcquisitionNotifier() {
    }
}
