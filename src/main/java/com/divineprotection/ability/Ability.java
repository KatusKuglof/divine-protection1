package com.divineprotection.ability;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/** Behaviour of one protection. The manager only calls these for players who own it. */
public interface Ability {
    default void tick(ServerPlayer player) {
    }

    /** Called instead of tick for players who do not own the protection, to undo lasting effects. */
    default void inactive(ServerPlayer player) {
    }

    default void attack(ServerPlayer attacker, LivingEntity target, LivingIncomingDamageEvent event) {
    }

    default void hurt(ServerPlayer player, LivingIncomingDamageEvent event) {
    }

    default void death(ServerPlayer player, LivingDeathEvent event) {
    }

    default void projectile(ServerPlayer player, ProjectileImpactEvent event) {
    }

    /** Runs on both sides, because the client predicts mining. */
    default void breakSpeed(Player player, PlayerEvent.BreakSpeed event) {
    }

    default void drops(ServerPlayer player, BlockDropsEvent event) {
    }

    default void targeted(ServerPlayer player, Mob mob) {
    }

    /** @return true if the active ability did something and its cooldown should start */
    default boolean activate(ServerPlayer player) {
        return false;
    }

    /** Full cooldown in ticks, or 0 if there is none. */
    default int cooldownTicks() {
        return 0;
    }

    /** Values for the "protection.divineprotection.<id>.details" text, read from the config. */
    default Object[] details() {
        return new Object[0];
    }

    static int percent(double fraction) {
        return (int) Math.round(fraction * 100);
    }
}
