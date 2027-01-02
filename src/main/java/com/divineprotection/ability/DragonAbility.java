package com.divineprotection.ability;

import com.divineprotection.player.ModAttachments;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Toggles wings that glide like an elytra without using the chest slot. */
public final class DragonAbility implements Ability {
    /** Used on both sides by the flight mixins and the renderer. */
    public static boolean wingsOpen(LivingEntity entity) {
        return entity instanceof Player player && player.getData(ModAttachments.DRAGON_WINGS);
    }

    @Override
    public boolean activate(ServerPlayer player) {
        boolean open = !wingsOpen(player);
        setWings(player, open);
        player.displayClientMessage(Component.translatable(
                "ability.divineprotection.dragon." + (open ? "opened" : "closed")), true);
        return true;
    }

    @Override
    public void inactive(ServerPlayer player) {
        if (wingsOpen(player)) {
            setWings(player, false);
        }
    }

    private static void setWings(ServerPlayer player, boolean open) {
        player.setData(ModAttachments.DRAGON_WINGS, open);
        player.syncData(ModAttachments.DRAGON_WINGS);
        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP,
                SoundSource.PLAYERS, 0.8F, open ? 1.2F : 0.8F);
    }
}
