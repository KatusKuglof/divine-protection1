package com.divineprotection.ability;

import com.divineprotection.player.PlayerDataManager;
import com.divineprotection.protection.DivineProtection;
import com.divineprotection.protection.ModProtections;
import com.divineprotection.protection.ProtectionCategory;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Forwards game events to the abilities of the protections a player owns. */
public final class AbilityManager {
    public static void register(IEventBus bus) {
        bus.addListener(AbilityManager::onTick);
        bus.addListener(AbilityManager::onDamage);
        bus.addListener(AbilityManager::onDeath);
        bus.addListener(AbilityManager::onProjectile);
        bus.addListener(AbilityManager::onBreakSpeed);
        bus.addListener(AbilityManager::onDrops);
        bus.addListener(AbilityManager::onTarget);
    }

    /** All checks happen here, on the server. */
    public static boolean activate(ServerPlayer player, DivineProtection protection) {
        String key = "ability.divineprotection.";
        if (!PlayerDataManager.get(player).protections().contains(protection.id())
                || !protection.categories().contains(ProtectionCategory.ACTIVE)
                || !player.isAlive() || player.isSpectator()) {
            player.displayClientMessage(Component.translatable(key + "unavailable", protection.displayName()), true);
            return false;
        }
        long remaining = AbilityCooldownManager.remaining(player, protection.id());
        if (remaining > 0) {
            player.displayClientMessage(Component.translatable(key + "cooldown", (remaining + 19) / 20), true);
            return false;
        }
        if (!protection.ability().activate(player)) {
            return false;
        }
        AbilityCooldownManager.start(player, protection.id(), protection.ability().cooldownTicks());
        return true;
    }

    private static void forOwned(Player player, Consumer<Ability> action) {
        PlayerDataManager.owned(player).forEach(protection -> action.accept(protection.ability()));
    }

    private static void onTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && !(player instanceof FakePlayer)) {
            Set<ResourceLocation> owned = PlayerDataManager.get(player).protections();
            for (DivineProtection protection : ModProtections.REGISTRY) {
                if (owned.contains(protection.id())) {
                    protection.ability().tick(player);
                } else {
                    protection.ability().inactive(player);
                }
            }
        }
    }

    private static void onDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer attacker && attacker != event.getEntity()) {
            forOwned(attacker, ability -> ability.attack(attacker, event.getEntity(), event));
        }
        if (event.getEntity() instanceof ServerPlayer player && !event.isCanceled()) {
            forOwned(player, ability -> ability.hurt(player, event));
        }
    }

    private static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !event.isCanceled()) {
            forOwned(player, ability -> ability.death(player, event));
        }
    }

    private static void onProjectile(ProjectileImpactEvent event) {
        if (event.getRayTraceResult() instanceof EntityHitResult hit
                && hit.getEntity() instanceof ServerPlayer player) {
            forOwned(player, ability -> ability.projectile(player, event));
        }
    }

    private static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        forOwned(event.getEntity(), ability -> ability.breakSpeed(event.getEntity(), event));
    }

    private static void onDrops(BlockDropsEvent event) {
        if (event.getBreaker() instanceof ServerPlayer player && !(player instanceof FakePlayer)) {
            forOwned(player, ability -> ability.drops(player, event));
        }
    }

    private static void onTarget(LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() instanceof ServerPlayer player
                && event.getEntity() instanceof Mob mob && mob.getTarget() != player) {
            forOwned(player, ability -> ability.targeted(player, mob));
        }
    }

    private AbilityManager() {
    }
}
