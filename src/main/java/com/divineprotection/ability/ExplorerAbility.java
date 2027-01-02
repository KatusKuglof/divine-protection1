package com.divineprotection.ability;

import com.divineprotection.DivineProtectionMod;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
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

    private static final int PURPLE = 0xB45CFF;

    @Override
    public boolean activate(ServerPlayer player) {
        BlockPos from = player.blockPosition();
        BlockPos found = player.serverLevel().findNearestMapStructure(TARGETS, from,
                AbilityConfig.explorerRadius.get().intValue(), false);
        if (found == null) {
            showCentered(player, Component.translatable("ability.divineprotection.explorer.none"));
            return false;
        }
        double dx = found.getX() - from.getX();
        double dz = found.getZ() - from.getZ();
        int sector = Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(-dx, dz)) / 45.0), 8);
        showCentered(player, Component.translatable("ability.divineprotection.explorer.found",
                purple(Component.translatable("ability.divineprotection.explorer.blocks",
                        (int) Math.sqrt(dx * dx + dz * dz))),
                purple(Component.translatable("ability.divineprotection.direction." + DIRECTIONS[sector]))));
        return true;
    }

    private static Component purple(MutableComponent text) {
        return text.withStyle(style -> style.withColor(PURPLE));
    }

    /** Light blue text in the middle of the screen. A subtitle only shows together with a title. */
    private static void showCentered(ServerPlayer player, MutableComponent text) {
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 80, 20));
        player.connection.send(new ClientboundSetSubtitleTextPacket(text.withStyle(ChatFormatting.AQUA)));
        player.connection.send(new ClientboundSetTitleTextPacket(Component.empty()));
    }

    @Override
    public Object[] details() {
        return new Object[]{AbilityConfig.explorerRadius.get().intValue()};
    }

    @Override
    public int cooldownTicks() {
        return (int) (AbilityConfig.explorerCooldown.get() * 20);
    }
}
