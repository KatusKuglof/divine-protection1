package com.divineprotection.player;

import com.divineprotection.config.ProtectionConfig;
import com.divineprotection.protection.DivineProtection;
import com.divineprotection.protection.ModProtections;
import com.divineprotection.protection.ProtectionCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** The only place player data is changed. Every change is made on the server, then synced. */
public final class PlayerDataManager {
    /** Read access on either side. On the client this is the copy sent by the server. */
    public static PlayerProtectionData get(Player player) {
        return player.getData(ModAttachments.PROTECTION_DATA);
    }

    /** Owned protections that are currently registered. */
    public static List<DivineProtection> owned(Player player) {
        return get(player).protections().stream()
                .map(ModProtections.REGISTRY::get)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * Protections the player can still earn: none once at the limit, unless they own the
     * Fiction Slayer. The operator command "grant" deliberately ignores the limit.
     */
    public static List<DivineProtection> obtainable(Player player) {
        Set<ResourceLocation> ids = get(player).protections();
        if (!ids.contains(ModProtections.FICTION_SLAYER.getId())
                && owned(player).size() >= ProtectionConfig.maxProtections()) {
            return List.of();
        }
        return ModProtections.REGISTRY.stream()
                .filter(protection -> !ids.contains(protection.id()))
                .toList();
    }

    /** @return false if the player already had it */
    public static boolean grant(ServerPlayer player, DivineProtection protection) {
        return syncIf(player, get(player).add(protection.id()));
    }

    /** @return false if the player did not have it */
    public static boolean revoke(ServerPlayer player, DivineProtection protection) {
        return syncIf(player, get(player).remove(protection.id()));
    }

    static void completeInitialAssignment(ServerPlayer player) {
        get(player).markInitialAssigned();
        player.syncData(ModAttachments.PROTECTION_DATA);
    }

    /** @return false if this advancement's one reward attempt was already spent */
    public static boolean useAdvancement(ServerPlayer player, ResourceLocation advancement) {
        return syncIf(player, get(player).useAdvancement(advancement));
    }

    public static void setCooldown(ServerPlayer player, ResourceLocation id, long end) {
        get(player).setCooldown(id, end);
        syncIf(player, true);
    }

    public static List<DivineProtection> activeAbilities(Player player) {
        return owned(player).stream()
                .filter(protection -> protection.categories().contains(ProtectionCategory.ACTIVE))
                .toList();
    }

    /** The chosen active ability, or the first owned one if nothing valid was chosen. */
    public static Optional<DivineProtection> selectedAbility(Player player) {
        List<DivineProtection> active = activeAbilities(player);
        ResourceLocation chosen = get(player).selectedAbility().orElse(null);
        return active.stream().filter(protection -> protection.id().equals(chosen)).findFirst()
                .or(() -> active.stream().findFirst());
    }

    public static void select(ServerPlayer player, DivineProtection protection) {
        if (activeAbilities(player).contains(protection)) {
            get(player).select(protection.id());
            syncIf(player, true);
        }
    }

    /** Clears everything, including the initial-assignment and advancement flags. */
    public static void reset(ServerPlayer player) {
        player.setData(ModAttachments.PROTECTION_DATA, new PlayerProtectionData());
        syncIf(player, true);
    }

    private static boolean syncIf(ServerPlayer player, boolean changed) {
        if (changed) {
            player.syncData(ModAttachments.PROTECTION_DATA);
        }
        return changed;
    }

    private PlayerDataManager() {
    }
}
