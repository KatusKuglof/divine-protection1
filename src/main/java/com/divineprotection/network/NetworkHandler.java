package com.divineprotection.network;

import com.divineprotection.ability.AbilityManager;
import com.divineprotection.client.AcquisitionClient;
import com.divineprotection.client.PhoenixClient;
import com.divineprotection.client.ScreenMessageClient;
import com.divineprotection.player.PlayerDataManager;
import com.divineprotection.protection.DivineProtection;
import com.divineprotection.protection.ModProtections;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class NetworkHandler {
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("3");
        // The client class is only loaded when the handler runs, which is never on a dedicated server.
        registrar.playToClient(PhoenixRevivePayload.TYPE, PhoenixRevivePayload.STREAM_CODEC,
                (payload, context) -> PhoenixClient.showRevival(payload.entityId()));
        registrar.playToClient(AcquisitionPayload.TYPE, AcquisitionPayload.STREAM_CODEC,
                (payload, context) -> AcquisitionClient.start(payload.entityId(), payload.protection()));
        registrar.playToClient(ScreenMessagePayload.TYPE, ScreenMessagePayload.STREAM_CODEC,
                (payload, context) -> ScreenMessageClient.show(payload.message()));
        registrar.playToServer(AbilityActionPayload.TYPE, AbilityActionPayload.STREAM_CODEC,
                NetworkHandler::onAbilityAction);
    }

    private static void onAbilityAction(AbilityActionPayload payload, IPayloadContext context) {
        DivineProtection protection = ModProtections.REGISTRY.get(payload.protection());
        if (protection == null || !(context.player() instanceof ServerPlayer player)) {
            return;
        }
        PlayerDataManager.select(player, protection);
        if (payload.activate()) {
            AbilityManager.activate(player, protection);
        }
    }

    private NetworkHandler() {
    }
}
