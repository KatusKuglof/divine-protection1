package com.divineprotection.client;

import com.divineprotection.DivineProtectionMod;
import com.divineprotection.client.gui.AbilityScreen;
import com.divineprotection.client.gui.CodexScreen;
import com.divineprotection.client.keybind.ModKeyMappings;
import com.divineprotection.client.render.DragonWingsLayer;
import com.divineprotection.network.AbilityActionPayload;
import com.divineprotection.player.PlayerDataManager;
import com.divineprotection.registry.ModParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

/** Client entry point: particles, wings and key bindings. */
@Mod(value = DivineProtectionMod.MOD_ID, dist = Dist.CLIENT)
public final class DivineProtectionClient {
    public DivineProtectionClient(IEventBus modBus) {
        modBus.addListener((RegisterParticleProvidersEvent event) -> {
            event.registerSpriteSet(ModParticles.RED_FLAME.get(), FlameParticle.Provider::new);
            event.registerSpriteSet(ModParticles.PURPLE_LIGHT.get(), FlameParticle.Provider::new);
            event.registerSpriteSet(ModParticles.GOLD_LIGHT.get(), FlameParticle.Provider::new);
        });
        modBus.addListener((RegisterKeyMappingsEvent event) -> {
            event.register(ModKeyMappings.OPEN_CODEX);
            event.register(ModKeyMappings.ABILITY_MENU);
            event.register(ModKeyMappings.USE_ABILITY);
        });
        modBus.addListener(DivineProtectionClient::addWingLayers);
        modBus.addListener((RegisterGuiLayersEvent event) -> event.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath(DivineProtectionMod.MOD_ID, "screen_message"),
                ScreenMessageClient::render));
        NeoForge.EVENT_BUS.addListener(DivineProtectionClient::onClientTick);
    }

    private static void addWingLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) {
                renderer.addLayer(new DragonWingsLayer(renderer));
            }
        }
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        PhoenixClient.tick();
        AcquisitionClient.tick();
        ScreenMessageClient.tick();
        Minecraft minecraft = Minecraft.getInstance();
        while (ModKeyMappings.OPEN_CODEX.consumeClick()) {
            if (minecraft.screen == null && minecraft.player != null) {
                minecraft.setScreen(new CodexScreen());
            }
        }
        while (ModKeyMappings.ABILITY_MENU.consumeClick()) {
            if (minecraft.screen == null && minecraft.player != null) {
                minecraft.setScreen(new AbilityScreen());
            }
        }
        while (ModKeyMappings.USE_ABILITY.consumeClick()) {
            if (minecraft.screen == null && minecraft.player != null) {
                PlayerDataManager.selectedAbility(minecraft.player).ifPresentOrElse(
                        protection -> PacketDistributor.sendToServer(
                                new AbilityActionPayload(protection.id(), true)),
                        () -> minecraft.player.displayClientMessage(
                                Component.translatable("ability.divineprotection.none"), true));
            }
        }
    }
}
