package com.divineprotection.client;

import com.divineprotection.protection.DivineProtection;
import com.divineprotection.protection.ModProtections;
import com.divineprotection.protection.ProtectionRarity;
import com.divineprotection.registry.ModParticles;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

/** The light show when someone receives a protection. */
public final class AcquisitionClient {
    private record Show(ProtectionRarity rarity, int age) {
    }

    /** Running animations by entity ID. */
    private static final Map<Integer, Show> SHOWS = new HashMap<>();

    public static void start(int entityId, ResourceLocation id) {
        DivineProtection protection = ModProtections.REGISTRY.get(id);
        if (protection == null) {
            return;
        }
        // The Phoenix arrives the same way it revives.
        if (protection == ModProtections.PHOENIX.get()) {
            PhoenixClient.showRevival(entityId);
        } else {
            SHOWS.put(entityId, new Show(protection.rarity(), 0));
        }
    }

    static void tick() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            SHOWS.clear();
            return;
        }
        SHOWS.entrySet().removeIf(entry -> {
            Entity entity = level.getEntity(entry.getKey());
            Show show = entry.getValue();
            boolean mythical = show.rarity() == ProtectionRarity.MYTHICAL;
            if (entity == null || show.age() >= (mythical ? 120 : 60)) {
                return true;
            }
            if (mythical) {
                heavenly(level, entity, show.age());
            } else {
                spiral(level, entity, show.age(), show.rarity() == ProtectionRarity.LEGENDARY
                        ? ModParticles.GOLD_LIGHT.get() : ModParticles.PURPLE_LIGHT.get());
            }
            entry.setValue(new Show(show.rarity(), show.age() + 1));
            return false;
        });
    }

    /** Two strands winding from the feet to above the head. */
    private static void spiral(ClientLevel level, Entity entity, int age, SimpleParticleType type) {
        for (int step = 0; step < 5; step++) {
            double turn = age + step / 5.0;
            double height = (turn % 30) / 30.0 * 2.6;
            for (int strand = 0; strand < 2; strand++) {
                double angle = turn * 0.45 + strand * Math.PI;
                light(level, type, entity.getX() + Math.cos(angle), entity.getY() + height,
                        entity.getZ() + Math.sin(angle), 0, 0.01, 0);
            }
        }
    }

    /** A golden pillar falls from the sky, bursts on arrival, then wraps the player in rings and wings of light. */
    private static void heavenly(ClientLevel level, Entity entity, int age) {
        SimpleParticleType gold = ModParticles.GOLD_LIGHT.get();
        RandomSource random = level.random;
        double x = entity.getX();
        double y = entity.getY();
        double z = entity.getZ();
        // The bottom of the pillar drops 40 blocks in the first second.
        double bottom = Math.max(0, 40 - age * 2.0);
        if (age < 90) {
            for (int i = 0; i < 70; i++) {
                double angle = random.nextDouble() * Math.PI * 2;
                double radius = Math.sqrt(random.nextDouble()) * 0.9;
                light(level, gold, x + Math.cos(angle) * radius, y + bottom + random.nextDouble() * (45 - bottom),
                        z + Math.sin(angle) * radius, 0, -0.15, 0);
            }
            for (int strand = 0; strand < 4; strand++) {
                for (int step = 0; step < 6; step++) {
                    double height = bottom + step * 1.5 + (age % 6) * 0.25;
                    double angle = age * 0.35 + height * 0.5 + strand * Math.PI / 2;
                    light(level, gold, x + Math.cos(angle) * 2.2, y + height, z + Math.sin(angle) * 2.2, 0, 0, 0);
                }
            }
        }
        if (age == 20) {
            level.addParticle(ParticleTypes.FLASH, true, x, y + 1, z, 0, 0, 0);
            for (int i = 0; i < 700; i++) {
                light(level, gold, x, y + 1, z, random.nextGaussian() * 0.3, random.nextGaussian() * 0.3,
                        random.nextGaussian() * 0.3);
            }
        }
        if (age >= 20 && age < 45) {
            for (int i = 0; i < 80; i++) {
                double angle = i * Math.PI / 40;
                double radius = (age - 20) * 0.35;
                light(level, gold, x + Math.cos(angle) * radius, y + 0.15, z + Math.sin(angle) * radius, 0, 0.02, 0);
            }
        }
        if (age >= 20) {
            for (int i = 0; i < 24; i++) {
                double angle = i * Math.PI / 12 + age * 0.1;
                light(level, gold, x + Math.cos(angle) * 0.6, y + 2.5, z + Math.sin(angle) * 0.6, 0, 0, 0);
            }
            for (int i = 0; i < 6; i++) {
                light(level, ParticleTypes.END_ROD, x + random.nextGaussian() * 2.5, y + random.nextDouble() * 4,
                        z + random.nextGaussian() * 2.5, 0, 0.05, 0);
            }
        }
    }

    private static void light(ClientLevel level, SimpleParticleType type, double x, double y, double z,
                              double dx, double dy, double dz) {
        level.addParticle(type, true, x, y, z, dx, dy, dz);
    }

    private AcquisitionClient() {
    }
}
