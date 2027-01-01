package com.divineprotection.config;

import com.divineprotection.protection.ProtectionRarity;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.EnumMap;
import java.util.Map;

/** Server settings, stored in divineprotection-server.toml. */
public final class ProtectionConfig {
    private static final Map<ProtectionRarity, ModConfigSpec.IntValue> INITIAL_WEIGHTS =
            new EnumMap<>(ProtectionRarity.class);

    public static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment("Relative chance of each rarity for a player's first protection.",
                        "A tier's weight is shared equally by the protections in it. 0 disables a tier.")
                .push("initial_weights");
        define(builder, ProtectionRarity.COMMON, "common", 50);
        define(builder, ProtectionRarity.UNCOMMON, "uncommon", 30);
        define(builder, ProtectionRarity.RARE, "rare", 15);
        define(builder, ProtectionRarity.LEGENDARY, "legendary", 5);
        builder.pop();
        SPEC = builder.build();
    }

    private static void define(ModConfigSpec.Builder builder, ProtectionRarity rarity, String key, int weight) {
        INITIAL_WEIGHTS.put(rarity, builder.defineInRange(key, weight, 0, 100_000));
    }

    public static int initialWeight(ProtectionRarity rarity) {
        return INITIAL_WEIGHTS.get(rarity).get();
    }

    private ProtectionConfig() {
    }
}
