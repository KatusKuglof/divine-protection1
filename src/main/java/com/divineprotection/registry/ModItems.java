package com.divineprotection.registry;

import com.divineprotection.DivineProtectionMod;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DivineProtectionMod.MOD_ID);

    /** Shown on screen during a Phoenix revival. */
    public static final DeferredItem<Item> PHOENIX_FEATHER = ITEMS.registerSimpleItem("phoenix_feather");

    private ModItems() {
    }
}
