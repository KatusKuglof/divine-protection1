package com.divineprotection;

import com.divineprotection.advancement.AdvancementRewardHandler;
import com.divineprotection.command.ProtectionCommands;
import com.divineprotection.config.ProtectionConfig;
import com.divineprotection.player.InitialProtectionHandler;
import com.divineprotection.player.ModAttachments;
import com.divineprotection.protection.ModProtections;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/** Common entry point, loaded on both the client and the dedicated server. */
@Mod(DivineProtectionMod.MOD_ID)
public final class DivineProtectionMod {
    public static final String MOD_ID = "divineprotection";
    private static final Logger LOGGER = LogUtils.getLogger();

    public DivineProtectionMod(IEventBus modBus, ModContainer container) {
        LOGGER.info("Loading {} {}", MOD_ID, container.getModInfo().getVersion());
        ModProtections.PROTECTIONS.register(modBus);
        ModAttachments.ATTACHMENT_TYPES.register(modBus);
        container.registerConfig(ModConfig.Type.SERVER, ProtectionConfig.SPEC);
        NeoForge.EVENT_BUS.addListener(ProtectionCommands::register);
        NeoForge.EVENT_BUS.addListener(InitialProtectionHandler::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(AdvancementRewardHandler::onAdvancement);
    }
}
