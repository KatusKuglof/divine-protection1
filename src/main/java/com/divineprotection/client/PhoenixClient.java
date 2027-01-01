package com.divineprotection.client;

import com.divineprotection.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

public final class PhoenixClient {
    public static void showRevival() {
        Minecraft.getInstance().gameRenderer.displayItemActivation(new ItemStack(ModItems.PHOENIX_FEATHER.get()));
    }

    private PhoenixClient() {
    }
}
