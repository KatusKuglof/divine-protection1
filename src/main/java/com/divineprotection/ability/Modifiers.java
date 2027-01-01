package com.divineprotection.ability;

import com.divineprotection.DivineProtectionMod;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/** Attribute bonuses that exist only while their condition holds. */
final class Modifiers {
    static void set(ServerPlayer player, Holder<Attribute> attribute, String name, double amount, boolean on) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(DivineProtectionMod.MOD_ID, name);
        if (on) {
            instance.addOrUpdateTransientModifier(
                    new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        } else {
            instance.removeModifier(id);
        }
    }

    private Modifiers() {
    }
}
