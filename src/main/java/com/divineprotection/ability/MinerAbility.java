package com.divineprotection.ability;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/** Faster mining, and plain stone or deepslate sometimes hides an ore. */
public final class MinerAbility implements Ability {
    private record Ore(Item item, int weight) {
    }

    private static final List<Ore> ORES = List.of(
            new Ore(Items.COAL, 35), new Ore(Items.RAW_COPPER, 20), new Ore(Items.RAW_IRON, 20),
            new Ore(Items.REDSTONE, 8), new Ore(Items.LAPIS_LAZULI, 7), new Ore(Items.RAW_GOLD, 6),
            new Ore(Items.DIAMOND, 3), new Ore(Items.EMERALD, 1));

    @Override
    public void breakSpeed(Player player, PlayerEvent.BreakSpeed event) {
        event.setNewSpeed((float) (event.getNewSpeed() * (1 + AbilityConfig.miningSpeed.get())));
    }

    @Override
    public void drops(ServerPlayer player, BlockDropsEvent event) {
        Block block = event.getState().getBlock();
        // A block that drops itself was mined with Silk Touch and could be placed and mined again.
        if (block != Blocks.STONE && block != Blocks.DEEPSLATE || event.getDrops().isEmpty()
                || event.getDrops().stream().anyMatch(drop -> drop.getItem().is(block.asItem()))
                || player.getRandom().nextDouble() >= AbilityConfig.oreChance.get()) {
            return;
        }
        int roll = player.getRandom().nextInt(ORES.stream().mapToInt(Ore::weight).sum());
        for (Ore ore : ORES) {
            roll -= ore.weight();
            if (roll < 0) {
                BlockPos pos = event.getPos();
                event.getDrops().add(new ItemEntity(event.getLevel(),
                        pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, new ItemStack(ore.item())));
                return;
            }
        }
    }

    @Override
    public Object[] details() {
        return new Object[]{Ability.percent(AbilityConfig.miningSpeed.get()), Ability.percent(AbilityConfig.oreChance.get())};
    }
}
