package com.divineprotection.ability;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Ability numbers, stored in divineprotection-abilities-server.toml. Bonuses: 0.25 means 25%. */
public final class AbilityConfig {
    public static final ModConfigSpec.DoubleValue damageBonus;
    public static final ModConfigSpec.DoubleValue strongBonus;
    public static final ModConfigSpec.DoubleValue strongHealth;
    public static final ModConfigSpec.DoubleValue attackSpeed;
    public static final ModConfigSpec.DoubleValue parryChance;
    public static final ModConfigSpec.DoubleValue phoenixCooldown;
    public static final ModConfigSpec.DoubleValue windRange;
    public static final ModConfigSpec.DoubleValue evasionChance;
    public static final ModConfigSpec.DoubleValue evasionCooldown;
    public static final ModConfigSpec.DoubleValue hazardReduction;
    public static final ModConfigSpec.DoubleValue wandererSpeed;
    public static final ModConfigSpec.DoubleValue miningSpeed;
    public static final ModConfigSpec.DoubleValue oreChance;
    public static final ModConfigSpec.DoubleValue hunterBonus;
    public static final ModConfigSpec.DoubleValue explorerCooldown;
    public static final ModConfigSpec.DoubleValue explorerRadius;

    public static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("sword_saint");
        damageBonus = b.defineInRange("damage_bonus", 0.4, 0.0, 10.0);
        strongBonus = b.defineInRange("strong_enemy_bonus", 0.25, 0.0, 10.0);
        strongHealth = b.defineInRange("strong_enemy_health", 50.0, 1.0, 10000.0);
        attackSpeed = b.defineInRange("attack_speed_bonus", 0.2, 0.0, 5.0);
        parryChance = b.defineInRange("parry_chance", 0.2, 0.0, 1.0);
        b.pop();
        b.push("phoenix");
        phoenixCooldown = b.defineInRange("cooldown_seconds", 3600.0, 0.0, 1000000.0);
        b.pop();
        b.push("wind_reading");
        windRange = b.defineInRange("range", 24.0, 1.0, 64.0);
        b.pop();
        b.push("arrow_evasion");
        evasionChance = b.defineInRange("chance", 0.6, 0.0, 1.0);
        evasionCooldown = b.defineInRange("cooldown_seconds", 3.0, 0.0, 3600.0);
        b.pop();
        b.push("wanderer");
        hazardReduction = b.defineInRange("hazard_reduction", 0.4, 0.0, 1.0);
        wandererSpeed = b.defineInRange("speed_bonus", 0.1, 0.0, 2.0);
        b.pop();
        b.push("miner");
        miningSpeed = b.defineInRange("mining_speed_bonus", 0.25, 0.0, 10.0);
        oreChance = b.defineInRange("stone_ore_chance", 0.1, 0.0, 1.0);
        b.pop();
        b.push("hunter");
        hunterBonus = b.defineInRange("damage_bonus", 0.15, 0.0, 10.0);
        b.pop();
        b.push("explorer");
        explorerCooldown = b.defineInRange("cooldown_seconds", 300.0, 0.0, 1000000.0);
        explorerRadius = b.defineInRange("search_radius_chunks", 50.0, 1.0, 200.0);
        b.pop();
        SPEC = b.build();
    }

    private AbilityConfig() {
    }
}
