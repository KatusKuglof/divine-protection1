package com.divineprotection.ability;

import com.divineprotection.protection.ModProtections;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

public final class HunterAbility implements Ability {
    private static final int WARNING_GAP_TICKS = 200;

    @Override
    public void attack(ServerPlayer attacker, LivingEntity target, LivingIncomingDamageEvent event) {
        if (target instanceof Enemy) {
            event.setAmount((float) (event.getAmount() * (1 + AbilityConfig.hunterBonus.get())));
        }
    }

    @Override
    public void targeted(ServerPlayer player, Mob mob) {
        ResourceLocation id = ModProtections.HUNTER.getId();
        if (mob instanceof Enemy && AbilityCooldownManager.ready(player, id)) {
            AbilityCooldownManager.start(player, id, WARNING_GAP_TICKS);
            player.playNotifySound(SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 1.0F, 0.6F);
            player.displayClientMessage(Component.translatable("ability.divineprotection.hunter.warning",
                    mob.getDisplayName()).withStyle(ChatFormatting.RED), true);
        }
    }

    @Override
    public Object[] details() {
        return new Object[]{Ability.percent(AbilityConfig.hunterBonus.get())};
    }
}
