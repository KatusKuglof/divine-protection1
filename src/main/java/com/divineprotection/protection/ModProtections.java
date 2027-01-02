package com.divineprotection.protection;

import com.divineprotection.DivineProtectionMod;
import com.divineprotection.ability.Ability;
import com.divineprotection.ability.DragonAbility;
import com.divineprotection.ability.FictionSlayerAbility;
import com.divineprotection.ability.WindReadingAbility;
import com.divineprotection.ability.ArrowEvasionAbility;
import com.divineprotection.ability.ExplorerAbility;
import com.divineprotection.ability.HunterAbility;
import com.divineprotection.ability.MinerAbility;
import com.divineprotection.ability.PhoenixAbility;
import com.divineprotection.ability.SwordSaintAbility;
import com.divineprotection.ability.WandererAbility;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The central registry. To add a protection, register it here and add its two language keys.
 * Addons can register their own through a DeferredRegister for {@link #REGISTRY_KEY}.
 */
public final class ModProtections {
    public static final ResourceKey<Registry<DivineProtection>> REGISTRY_KEY = ResourceKey.createRegistryKey(
            ResourceLocation.fromNamespaceAndPath(DivineProtectionMod.MOD_ID, "protections"));

    public static final DeferredRegister<DivineProtection> PROTECTIONS =
            DeferredRegister.create(REGISTRY_KEY, DivineProtectionMod.MOD_ID);

    public static final Registry<DivineProtection> REGISTRY =
            PROTECTIONS.makeRegistry(builder -> builder.sync(true));

    public static final DeferredHolder<DivineProtection, DivineProtection> SWORD_SAINT =
            register("sword_saint", ProtectionRarity.LEGENDARY, ProtectionOrigin.CANON, new SwordSaintAbility(), ProtectionCategory.PASSIVE, ProtectionCategory.CONDITIONAL);
    public static final DeferredHolder<DivineProtection, DivineProtection> PHOENIX =
            register("phoenix", ProtectionRarity.LEGENDARY, ProtectionOrigin.CANON, new PhoenixAbility(), ProtectionCategory.CONDITIONAL);
    public static final DeferredHolder<DivineProtection, DivineProtection> WIND_READING =
            register("wind_reading", ProtectionRarity.RARE, ProtectionOrigin.CANON, new WindReadingAbility(), ProtectionCategory.PASSIVE);
    public static final DeferredHolder<DivineProtection, DivineProtection> ARROW_EVASION =
            register("arrow_evasion", ProtectionRarity.EPIC, ProtectionOrigin.CANON, new ArrowEvasionAbility(), ProtectionCategory.PASSIVE);
    public static final DeferredHolder<DivineProtection, DivineProtection> FICTION_SLAYER =
            register("fiction_slayer", ProtectionRarity.MYTHICAL, ProtectionOrigin.CUSTOM, new FictionSlayerAbility(), ProtectionCategory.PASSIVE);
    public static final DeferredHolder<DivineProtection, DivineProtection> WANDERER =
            register("wanderer", ProtectionRarity.COMMON, ProtectionOrigin.CUSTOM, new WandererAbility(), ProtectionCategory.PASSIVE);
    public static final DeferredHolder<DivineProtection, DivineProtection> MINER =
            register("miner", ProtectionRarity.RARE, ProtectionOrigin.CUSTOM, new MinerAbility(), ProtectionCategory.PASSIVE);
    public static final DeferredHolder<DivineProtection, DivineProtection> HUNTER =
            register("hunter", ProtectionRarity.COMMON, ProtectionOrigin.CUSTOM, new HunterAbility(), ProtectionCategory.PASSIVE);
    public static final DeferredHolder<DivineProtection, DivineProtection> EXPLORER =
            register("explorer", ProtectionRarity.EPIC, ProtectionOrigin.CUSTOM, new ExplorerAbility(), ProtectionCategory.ACTIVE);

    public static final DeferredHolder<DivineProtection, DivineProtection> DRAGON =
            register("dragon", ProtectionRarity.MYTHICAL, ProtectionOrigin.CUSTOM, new DragonAbility(), ProtectionCategory.ACTIVE);

    private static DeferredHolder<DivineProtection, DivineProtection> register(
            String name, ProtectionRarity rarity, ProtectionOrigin origin, Ability ability,
            ProtectionCategory first, ProtectionCategory... others) {
        return PROTECTIONS.register(name, () -> new DivineProtection(rarity, origin, ability, first, others));
    }

    private ModProtections() {
    }
}
