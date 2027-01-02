package com.divineprotection.mixin;

import com.divineprotection.ability.DragonAbility;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Redirect(method = "updateFallFlying", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;canElytraFly(Lnet/minecraft/world/entity/LivingEntity;)Z"))
    private boolean divineprotection$canGlide(ItemStack chest, LivingEntity wearer) {
        return DragonAbility.wingsOpen(wearer) || chest.canElytraFly(wearer);
    }

    @Redirect(method = "updateFallFlying", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;elytraFlightTick(Lnet/minecraft/world/entity/LivingEntity;I)Z"))
    private boolean divineprotection$keepGliding(ItemStack chest, LivingEntity wearer, int flightTicks) {
        // With wings out, a worn elytra is not what carries the player, so it takes no wear.
        return DragonAbility.wingsOpen(wearer) || chest.elytraFlightTick(wearer, flightTicks);
    }
}
