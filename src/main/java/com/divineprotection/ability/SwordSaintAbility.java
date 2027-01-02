package com.divineprotection.ability;

import com.divineprotection.registry.ModSounds;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

public final class SwordSaintAbility implements Ability {
    @Override
    public void tick(ServerPlayer player) {
        Modifiers.set(player, Attributes.ATTACK_SPEED, "sword_saint",
                AbilityConfig.attackSpeed.get(), holdsSword(player));
    }

    @Override
    public void inactive(ServerPlayer player) {
        Modifiers.set(player, Attributes.ATTACK_SPEED, "sword_saint", 0, false);
    }

    @Override
    public void attack(ServerPlayer attacker, LivingEntity target, LivingIncomingDamageEvent event) {
        if (event.getSource().getDirectEntity() != attacker || !holdsSword(attacker)) {
            return;
        }
        double bonus = AbilityConfig.damageBonus.get();
        if (target.getMaxHealth() >= AbilityConfig.strongHealth.get()) {
            bonus += AbilityConfig.strongBonus.get();
        }
        event.setAmount((float) (event.getAmount() * (1 + bonus)));
    }

    @Override
    public void hurt(ServerPlayer player, LivingIncomingDamageEvent event) {
        boolean melee = event.getSource().getDirectEntity() instanceof LivingEntity
                && event.getSource().getDirectEntity() == event.getSource().getEntity();
        if (melee && holdsSword(player) && player.getRandom().nextDouble() < AbilityConfig.parryChance.get()) {
            event.setCanceled(true);
            player.serverLevel().playSound(null, player.blockPosition(), ModSounds.PARRY.get(),
                    SoundSource.PLAYERS, 1.0F, 1.0F);
        }
    }

    private static boolean holdsSword(ServerPlayer player) {
        return player.getMainHandItem().is(ItemTags.SWORDS);
    }

    @Override
    public Object[] details() {
        return new Object[]{Ability.percent(AbilityConfig.damageBonus.get()), Ability.percent(AbilityConfig.attackSpeed.get()), Ability.percent(AbilityConfig.parryChance.get()), Ability.percent(AbilityConfig.strongBonus.get()), AbilityConfig.strongHealth.get().intValue()};
    }
}
