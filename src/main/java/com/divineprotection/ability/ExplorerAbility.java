package com.divineprotection.ability;

import com.divineprotection.DivineProtectionMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;

/** Active: points the way to the nearest structure in the explorer_targets tag. */
public final class ExplorerAbility implements Ability {
    private static final TagKey<Structure> TARGETS = TagKey.create(Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath(DivineProtectionMod.MOD_ID, "explorer_targets"));
    private static final String[] DIRECTIONS = {"south", "southwest", "west", "northwest",
            "north", "northeast", "east", "southeast"};

    @Override
    public boolean activate(ServerPlayer player) {
        BlockPos from = player.blockPosition();
        BlockPos found = player.serverLevel().findNearestMapStructure(TARGETS, from,
                AbilityConfig.explorerRadius.get().intValue(), false);
        if (found == null) {
            player.sendSystemMessage(Component.translatable("ability.divineprotection.explorer.none"));
            return false;
        }
        double dx = found.getX() - from.getX();
        double dz = found.getZ() - from.getZ();
        int sector = Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(-dx, dz)) / 45.0), 8);
        player.sendSystemMessage(Component.translatable("ability.divineprotection.explorer.found",
                (int) Math.sqrt(dx * dx + dz * dz),
                Component.translatable("ability.divineprotection.direction." + DIRECTIONS[sector])));
        return true;
    }

    @Override
    public int activationCooldown() {
        return (int) (AbilityConfig.explorerCooldown.get() * 20);
    }
}
