package com.divineprotection.protection;

import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** Immutable definition of one Divine Protection. Per-player state is stored elsewhere. */
public class DivineProtection {
    private final ProtectionRarity rarity;
    private final ProtectionOrigin origin;
    private final Set<ProtectionCategory> categories;

    public DivineProtection(ProtectionRarity rarity, ProtectionOrigin origin,
                            ProtectionCategory first, ProtectionCategory... others) {
        this.rarity = rarity;
        this.origin = origin;
        this.categories = Collections.unmodifiableSet(EnumSet.of(first, others));
    }

    public ProtectionRarity rarity() {
        return rarity;
    }

    public ProtectionOrigin origin() {
        return origin;
    }

    public Set<ProtectionCategory> categories() {
        return categories;
    }

    public ResourceLocation id() {
        return ModProtections.REGISTRY.getKey(this);
    }

    public MutableComponent displayName() {
        return Component.translatable(Util.makeDescriptionId("protection", id())).withStyle(rarity.color());
    }

    public MutableComponent description() {
        return Component.translatable(Util.makeDescriptionId("protection", id()) + ".description");
    }
}
