package com.divineprotection.player;

import com.divineprotection.config.ProtectionConfig;
import com.divineprotection.protection.DivineProtection;
import com.divineprotection.protection.ModProtections;
import com.divineprotection.protection.ProtectionPicker;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;

/** Gives every player one random protection, once. */
public final class InitialProtectionHandler {
    /** Wait until the client has finished loading, so that the title is actually seen. */
    private static final int DELAY_TICKS = 60;

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player instanceof FakePlayer
                || player.tickCount < DELAY_TICKS || PlayerDataManager.get(player).initialAssigned()) {
            return;
        }

        List<DivineProtection> candidates = ModProtections.REGISTRY.stream()
                .filter(p -> !PlayerDataManager.get(player).protections().contains(p.id()))
                .toList();
        if (candidates.isEmpty()) {
            PlayerDataManager.completeInitialAssignment(player);
            return;
        }

        // Stays unassigned if the config gives every candidate a weight of zero.
        ProtectionPicker.pick(candidates, ProtectionConfig::initialWeight, player.getRandom())
                .ifPresent(protection -> {
                    PlayerDataManager.grant(player, protection);
                    PlayerDataManager.completeInitialAssignment(player);
                    AcquisitionNotifier.announce(player, protection);
                });
    }

    private InitialProtectionHandler() {
    }
}
