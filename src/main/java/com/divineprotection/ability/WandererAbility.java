package com.divineprotection.ability;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

public final class WandererAbility implements Ability {
    @Override
    public void tick(ServerPlayer player) {
        Modifiers.set(player, Attributes.MOVEMENT_SPEED, "wanderer", AbilityConfig.wandererSpeed.get(), true);
    }

    @Override
    public void inactive(ServerPlayer player) {
        Modifiers.set(player, Attributes.MOVEMENT_SPEED, "wanderer", 0, false);
    }

    @Override
    public void hurt(ServerPlayer player, LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        if (source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_FIRE)
                || source.is(DamageTypeTags.IS_DROWNING) || source.is(DamageTypeTags.IS_FREEZING)
                || source.is(DamageTypes.CACTUS)) {
            event.setAmount((float) (event.getAmount() * (1 - AbilityConfig.hazardReduction.get())));
        }
    }

    @Override
    public Object[] details() {
        return new Object[]{Ability.percent(AbilityConfig.hazardReduction.get()), Ability.percent(AbilityConfig.wandererSpeed.get())};
    }
}
