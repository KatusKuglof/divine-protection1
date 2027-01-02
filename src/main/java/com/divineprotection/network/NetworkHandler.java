package com.divineprotection.network;

import com.divineprotection.client.PhoenixClient;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class NetworkHandler {
    public static void register(RegisterPayloadHandlersEvent event) {
        // The client class is only loaded when the handler runs, which is never on a dedicated server.
        event.registrar("1").playToClient(PhoenixRevivePayload.TYPE, PhoenixRevivePayload.STREAM_CODEC,
                (payload, context) -> PhoenixClient.showRevival(payload.entityId()));
    }

    private NetworkHandler() {
    }
}
