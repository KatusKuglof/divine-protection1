package com.divineprotection.ability;

import com.divineprotection.player.PlayerDataManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Cooldowns are saved with the player and measured in overworld game time. */
public final class AbilityCooldownManager {
    public static long remaining(Player player, ResourceLocation id) {
        return Math.max(0, PlayerDataManager.get(player).cooldownEnd(id) - player.level().getGameTime());
    }

    public static boolean ready(Player player, ResourceLocation id) {
        return remaining(player, id) == 0;
    }

    public static void start(ServerPlayer player, ResourceLocation id, int ticks) {
        if (ticks > 0) {
            PlayerDataManager.setCooldown(player, id, player.server.overworld().getGameTime() + ticks);
        }
    }

    private AbilityCooldownManager() {
    }
}
