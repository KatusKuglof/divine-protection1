package com.divineprotection.registry;

import com.divineprotection.DivineProtectionMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, DivineProtectionMod.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> PHOENIX_CRY = register("phoenix_cry");
    public static final DeferredHolder<SoundEvent, SoundEvent> PARRY = register("parry");
    public static final DeferredHolder<SoundEvent, SoundEvent> TELEPORT = register("teleport");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(DivineProtectionMod.MOD_ID, name)));
    }

    private ModSounds() {
    }
}
