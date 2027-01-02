package com.divineprotection.config;

import com.divineprotection.protection.ProtectionRarity;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

/** Server settings, stored in divineprotection-server.toml. */
public final class ProtectionConfig {
    private static final Map<ProtectionRarity, ModConfigSpec.DoubleValue> WEIGHTS =
            new EnumMap<>(ProtectionRarity.class);

    private static final Map<ProtectionRarity, ModConfigSpec.DoubleValue> REWARD_CHANCES =
            new EnumMap<>(ProtectionRarity.class);
    private static final ModConfigSpec.DoubleValue FICTION_SLAYER_MULTIPLIER;
    private static final ModConfigSpec.DoubleValue MAX_REWARD_CHANCE;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> OVERRIDES;

    private static final ModConfigSpec.IntValue MAX_PROTECTIONS;

    public static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        MAX_PROTECTIONS = builder
                .comment("Most protections a player can earn. Owners of the Fiction Slayer have no limit.")
                .defineInRange("max_protections", 4, 1, 1000);

        builder.comment("Relative chance of each rarity for a first or guaranteed protection.",
                        "A tier's weight is shared equally by the protections in it. 0 disables a tier.")
                .push("rarity_weights");
        defineWeight(builder, ProtectionRarity.COMMON, "common", 50.0);
        defineWeight(builder, ProtectionRarity.RARE, "rare", 30.0);
        defineWeight(builder, ProtectionRarity.EPIC, "epic", 15.0);
        defineWeight(builder, ProtectionRarity.LEGENDARY, "legendary", 5.0);
        defineWeight(builder, ProtectionRarity.MYTHICAL, "mythical", 0.5);
        builder.pop();

        builder.comment("Percent chance that a normal advancement gives a protection of each rarity.")
                .push("rarity_chances");
        defineChance(builder, ProtectionRarity.COMMON, "common", 15.0);
        defineChance(builder, ProtectionRarity.RARE, "rare", 5.0);
        defineChance(builder, ProtectionRarity.EPIC, "epic", 2.0);
        defineChance(builder, ProtectionRarity.LEGENDARY, "legendary", 1.0);
        defineChance(builder, ProtectionRarity.MYTHICAL, "mythical", 0.5);
        builder.pop();

        builder.push("advancement_rewards");
        FICTION_SLAYER_MULTIPLIER = builder
                .comment("Multiplies normal advancement chances for owners of the Fiction Slayer.")
                .defineInRange("fiction_slayer_multiplier", 3.0, 1.0, 100.0);
        MAX_REWARD_CHANCE = builder
                .comment("Highest total percent chance of a normal advancement, after the multiplier.")
                .defineInRange("max_chance", 100.0, 0.0, 100.0);
        OVERRIDES = builder
                .comment("Total percent chance for single advancements, e.g. \"minecraft:story/mine_diamond=40\".",
                        "100 guarantees a protection and 0 disables the reward.")
                .defineListAllowEmpty("overrides", List.<String>of(), () -> "minecraft:story/mine_diamond=40",
                        entry -> entry instanceof String text && isValidOverride(text));
        builder.pop();
        SPEC = builder.build();
    }

    private static void defineWeight(ModConfigSpec.Builder builder, ProtectionRarity rarity, String key,
                                     double weight) {
        WEIGHTS.put(rarity, builder.defineInRange(key, weight, 0.0, 100_000.0));
    }

    private static void defineChance(ModConfigSpec.Builder builder, ProtectionRarity rarity, String key,
                                     double chance) {
        REWARD_CHANCES.put(rarity, builder.defineInRange(key, chance, 0.0, 100.0));
    }

    private static boolean isValidOverride(String entry) {
        String[] parts = entry.split("=", -1);
        if (parts.length != 2 || ResourceLocation.tryParse(parts[0]) == null) {
            return false;
        }
        try {
            double chance = Double.parseDouble(parts[1]);
            return chance >= 0 && chance <= 100;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static OptionalDouble override(ResourceLocation advancement) {
        for (String entry : OVERRIDES.get()) {
            String[] parts = entry.split("=", -1);
            if (advancement.equals(ResourceLocation.tryParse(parts[0]))) {
                return OptionalDouble.of(Double.parseDouble(parts[1]));
            }
        }
        return OptionalDouble.empty();
    }

    public static double rewardChance(ProtectionRarity rarity) {
        return REWARD_CHANCES.get(rarity).get();
    }

    public static double fictionSlayerMultiplier() {
        return FICTION_SLAYER_MULTIPLIER.get();
    }

    public static double maxRewardChance() {
        return MAX_REWARD_CHANCE.get();
    }

    public static double rarityWeight(ProtectionRarity rarity) {
        return WEIGHTS.get(rarity).get();
    }

    public static int maxProtections() {
        return MAX_PROTECTIONS.get();
    }

    private ProtectionConfig() {
    }
}
