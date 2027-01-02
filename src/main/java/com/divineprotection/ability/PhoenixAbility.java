package com.divineprotection.ability;

import com.divineprotection.network.PhoenixRevivePayload;
import com.divineprotection.protection.ModProtections;
import com.divineprotection.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.neoforge.common.EffectCures;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Works like a Totem of Undying without using an item, with a long cooldown. */
public final class PhoenixAbility implements Ability {
    @Override
    public void death(ServerPlayer player, LivingDeathEvent event) {
        // Void and /kill cannot be survived, which also rules out endless revival.
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || !AbilityCooldownManager.ready(player, ModProtections.PHOENIX.getId())) {
            return;
        }
        event.setCanceled(true);
        AbilityCooldownManager.start(player, ModProtections.PHOENIX.getId(),
                (int) (AbilityConfig.phoenixCooldown.get() * 20));

        player.setHealth(1.0F);
        player.clearFire();
        player.removeEffectsCuredBy(EffectCures.PROTECTED_BY_TOTEM);
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));

        ServerLevel level = player.serverLevel();
        level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.PHOENIX_CRY.get(),
                SoundSource.PLAYERS, 1.5F, 1.0F);

        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new PhoenixRevivePayload(player.getId()));
        player.sendSystemMessage(Component.translatable("ability.divineprotection.phoenix.revived")
                .withStyle(ChatFormatting.GOLD));
    }

    @Override
    public int cooldownTicks() {
        return (int) (AbilityConfig.phoenixCooldown.get() * 20);
    }
}
