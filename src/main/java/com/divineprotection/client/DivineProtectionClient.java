package com.divineprotection.client;

import com.divineprotection.DivineProtectionMod;
import com.divineprotection.registry.ModParticles;
import net.minecraft.client.particle.FlameParticle;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Client entry point for particles and their animation. */
@Mod(value = DivineProtectionMod.MOD_ID, dist = Dist.CLIENT)
public final class DivineProtectionClient {
    public DivineProtectionClient(IEventBus modBus) {
        modBus.addListener((RegisterParticleProvidersEvent event) ->
                event.registerSpriteSet(ModParticles.RED_FLAME.get(), FlameParticle.Provider::new));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> PhoenixClient.tick());
    }
}
