package com.divineprotection.ability;

import com.divineprotection.network.PhoenixRevivePayload;
import com.divineprotection.protection.ModProtections;
import com.divineprotection.registry.ModSounds;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.neoforge.common.EffectCures;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Works like a Totem of Undying without using an item, with a long cooldown. */
public final class PhoenixAbility implements Ability {
    private static final int ANIMATION_TICKS = 50;
    /** Ticks since revival, per player. Only for the particle show, so it is not saved. */
    private final Map<UUID, Integer> animations = new HashMap<>();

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
                SoundSource.PLAYERS, 2.0F, 1.0F);
        level.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.0F, 0.7F);
        burst(level, player, ParticleTypes.FLAME, 250, 0.35);
        burst(level, player, ParticleTypes.LAVA, 40, 0.1);
        burst(level, player, ParticleTypes.TOTEM_OF_UNDYING, 120, 0.6);
        level.sendParticles(ParticleTypes.FLASH, player.getX(), player.getY() + 1, player.getZ(), 1, 0, 0, 0, 0);
        animations.put(player.getUUID(), 0);

        PacketDistributor.sendToPlayer(player, PhoenixRevivePayload.INSTANCE);
        player.sendSystemMessage(Component.translatable("ability.divineprotection.phoenix.revived")
                .withStyle(ChatFormatting.GOLD));
    }

    @Override
    public void tick(ServerPlayer player) {
        Integer age = animations.get(player.getUUID());
        if (age == null) {
            return;
        }
        spiral(player, age);
        if (age % 4 == 0) {
            wings(player);
        }
        if (age >= ANIMATION_TICKS) {
            animations.remove(player.getUUID());
        } else {
            animations.put(player.getUUID(), age + 1);
        }
    }

    private static void burst(ServerLevel level, ServerPlayer player, ParticleOptions type, int count, double speed) {
        level.sendParticles(type, player.getX(), player.getY() + 1, player.getZ(), count, 0.4, 0.7, 0.4, speed);
    }

    /** Two flame strands and an expanding ring of soul fire. Particles never ignite anything. */
    private static void spiral(ServerPlayer player, int age) {
        ServerLevel level = player.serverLevel();
        double height = (age % 25) / 25.0 * 2.6;
        for (int strand = 0; strand < 2; strand++) {
            double angle = age * 0.5 + strand * Math.PI;
            point(level, ParticleTypes.FLAME, player.getX() + Math.cos(angle) * 1.1,
                    player.getY() + height, player.getZ() + Math.sin(angle) * 1.1);
        }
        if (age < 12) {
            for (int i = 0; i < 32; i++) {
                double angle = i * Math.PI / 16;
                double radius = 0.5 + age * 0.35;
                point(level, ParticleTypes.SOUL_FIRE_FLAME, player.getX() + Math.cos(angle) * radius,
                        player.getY() + 0.15, player.getZ() + Math.sin(angle) * radius);
            }
        }
    }

    /** Burning wings spread behind the back. */
    private static void wings(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        double yaw = Math.toRadians(player.yBodyRot);
        double rightX = Math.cos(yaw);
        double rightZ = Math.sin(yaw);
        double backX = Math.sin(yaw) * 0.4;
        double backZ = -Math.cos(yaw) * 0.4;
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 1; i <= 12; i++) {
                double span = side * i * 0.2;
                double top = 1.3 + Math.sin(i / 12.0 * Math.PI * 0.75) * 0.9;
                for (int feather = 0; feather < 3; feather++) {
                    point(level, ParticleTypes.SMALL_FLAME, player.getX() + backX + rightX * span,
                            player.getY() + top - feather * 0.25, player.getZ() + backZ + rightZ * span);
                }
            }
        }
    }

    private static void point(ServerLevel level, ParticleOptions type, double x, double y, double z) {
        level.sendParticles(type, x, y, z, 1, 0, 0, 0, 0);
    }
}
