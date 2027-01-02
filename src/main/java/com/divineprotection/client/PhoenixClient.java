package com.divineprotection.client;

import com.divineprotection.registry.ModItems;
import com.divineprotection.registry.ModParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/** The red fire of a Phoenix revival. Particles never ignite anything. */
public final class PhoenixClient {
    private static final int DURATION_TICKS = 80;
    /** Ticks since revival, by entity ID. */
    private static final Map<Integer, Integer> ANIMATIONS = new HashMap<>();

    public static void showRevival(int entityId) {
        ANIMATIONS.put(entityId, 0);
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.player.getId() == entityId) {
            minecraft.gameRenderer.displayItemActivation(new ItemStack(ModItems.PHOENIX_FEATHER.get()));
        }
    }

    static void tick() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            ANIMATIONS.clear();
            return;
        }
        ANIMATIONS.entrySet().removeIf(entry -> {
            Entity entity = level.getEntity(entry.getKey());
            int age = entry.getValue();
            if (!(entity instanceof LivingEntity living) || age >= DURATION_TICKS) {
                return true;
            }
            if (age == 0) {
                burst(level, living);
            }
            spiral(level, living, age);
            if (age % 3 == 0) {
                wings(level, living, age);
            }
            entry.setValue(age + 1);
            return false;
        });
    }

    private static void burst(ClientLevel level, LivingEntity entity) {
        RandomSource random = level.random;
        for (int i = 0; i < 600; i++) {
            flame(level, entity.getX(), entity.getY() + 1, entity.getZ(),
                    random.nextGaussian() * 0.22, random.nextGaussian() * 0.22, random.nextGaussian() * 0.22);
        }
    }

    /** Four rising strands, and a ring of fire that spreads along the ground at the start. */
    private static void spiral(ClientLevel level, LivingEntity entity, int age) {
        for (int strand = 0; strand < 4; strand++) {
            for (int step = 0; step < 3; step++) {
                double turn = age + step / 3.0;
                double angle = turn * 0.4 + strand * Math.PI / 2;
                flame(level, entity.getX() + Math.cos(angle) * 1.2, entity.getY() + (turn % 30) / 30.0 * 3.2,
                        entity.getZ() + Math.sin(angle) * 1.2, 0, 0.03, 0);
            }
        }
        if (age < 14) {
            for (int i = 0; i < 72; i++) {
                double angle = i * Math.PI / 36;
                double radius = 0.5 + age * 0.4;
                flame(level, entity.getX() + Math.cos(angle) * radius, entity.getY() + 0.15,
                        entity.getZ() + Math.sin(angle) * radius, 0, 0.02, 0);
            }
        }
    }

    /** Wings about nine blocks across, slowly beating, with layered feathers. */
    private static void wings(ClientLevel level, LivingEntity entity, int age) {
        double yaw = Math.toRadians(entity.yBodyRot);
        double rightX = Math.cos(yaw);
        double rightZ = Math.sin(yaw);
        double backX = Math.sin(yaw) * 0.5;
        double backZ = -Math.cos(yaw) * 0.5;
        double beat = Math.sin(age * 0.25) * 0.5;
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 1; i <= 24; i++) {
                double along = i / 24.0;
                double span = side * (0.2 + along * 4.3);
                double top = 1.4 + Math.sin(along * Math.PI * 0.7) * 1.8 + along * beat;
                int feathers = 4 + (int) (Math.sin(along * Math.PI) * 5);
                for (int feather = 0; feather < feathers; feather++) {
                    flame(level, entity.getX() + backX + rightX * span, entity.getY() + top - feather * 0.2,
                            entity.getZ() + backZ + rightZ * span, 0, 0.005, 0);
                }
            }
        }
    }

    private static void flame(ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
        level.addParticle(ModParticles.RED_FLAME.get(), true, x, y, z, dx, dy, dz);
    }

    private PhoenixClient() {
    }
}
