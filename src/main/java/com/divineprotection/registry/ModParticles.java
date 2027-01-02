package com.divineprotection.registry;

import com.divineprotection.DivineProtectionMod;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, DivineProtectionMod.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> RED_FLAME =
            PARTICLES.register("red_flame", () -> new SimpleParticleType(true));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PURPLE_LIGHT =
            PARTICLES.register("purple_light", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> GOLD_LIGHT =
            PARTICLES.register("gold_light", () -> new SimpleParticleType(true));

    private ModParticles() {
    }
}
