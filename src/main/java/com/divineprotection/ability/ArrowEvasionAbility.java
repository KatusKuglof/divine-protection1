package com.divineprotection.ability;

import com.divineprotection.protection.ModProtections;
import com.divineprotection.registry.ModSounds;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;

/** Arrows, tridents and a few other projectiles miss: their target teleports out of the way. */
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
            teleportAway(player);
        }
    }

    /** Moves 4 to 7 blocks away, only onto nearby ground. The dodge counts even if no spot is found. */
    private static void teleportAway(ServerPlayer player) {
        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        ServerLevel level = player.serverLevel();
        for (int attempt = 0; attempt < 24 && !player.isPassenger(); attempt++) {
            double angle = player.getRandom().nextDouble() * Math.PI * 2;
            double distance = 4 + player.getRandom().nextDouble() * 3;
            double targetX = x + Math.cos(angle) * distance;
            double targetZ = z + Math.sin(angle) * distance;
            if (hasGround(level, BlockPos.containing(targetX, y + 2, targetZ))
                    && player.randomTeleport(targetX, y + 2, targetZ, true)) {
                player.resetFallDistance();
                break;
            }
        }
        // Heard both where the player left and where they arrived.
        level.playSound(null, x, y, z, ModSounds.TELEPORT.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.TELEPORT.get(),
                SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    /** Stops a dodge from dropping the player off a cliff. */
    private static boolean hasGround(ServerLevel level, BlockPos from) {
        for (int down = 0; down <= 5; down++) {
            BlockPos pos = from.below(down);
            if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Object[] details() {
        return new Object[]{Ability.percent(AbilityConfig.evasionChance.get())};
    }

    @Override
    public int cooldownTicks() {
        return (int) (AbilityConfig.evasionCooldown.get() * 20);
    }
}
