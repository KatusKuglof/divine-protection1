package com.divineprotection.ability;

import com.divineprotection.protection.ModProtections;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;

/** Arrows, tridents and a few other projectiles may pass straight through their target. */
public final class ArrowEvasionAbility implements Ability {
    private static final Set<EntityType<?>> OTHER_PROJECTILES = Set.of(EntityType.FIREBALL,
            EntityType.SMALL_FIREBALL, EntityType.SHULKER_BULLET, EntityType.LLAMA_SPIT, EntityType.SNOWBALL);
    /** A dodged projectile keeps overlapping its target, so it has to stay dodged. */
    private final Set<Projectile> dodged = Collections.newSetFromMap(new WeakHashMap<>());

    @Override
    public void projectile(ServerPlayer player, ProjectileImpactEvent event) {
        Projectile projectile = event.getProjectile();
        if (!(projectile instanceof AbstractArrow) && !OTHER_PROJECTILES.contains(projectile.getType())
                || projectile.getOwner() == player) {
            return;
        }
        if (dodged.contains(projectile)) {
            event.setCanceled(true);
            return;
        }
        ResourceLocation id = ModProtections.ARROW_EVASION.getId();
        if (AbilityCooldownManager.ready(player, id)
                && player.getRandom().nextDouble() < AbilityConfig.evasionChance.get()) {
            dodged.add(projectile);
            event.setCanceled(true);
            AbilityCooldownManager.start(player, id, (int) (AbilityConfig.evasionCooldown.get() * 20));
            player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP,
                    SoundSource.PLAYERS, 0.6F, 1.6F);
        }
    }
}
