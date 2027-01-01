package com.divineprotection.player;

import com.divineprotection.DivineProtectionMod;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, DivineProtectionMod.MOD_ID);

    /** Saved with the player, kept after death, and synced only to its owner. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<PlayerProtectionData>> PROTECTION_DATA =
            ATTACHMENT_TYPES.register("protection_data", () -> AttachmentType.builder(() -> new PlayerProtectionData())
                    .serialize(PlayerProtectionData.CODEC)
                    .copyOnDeath()
                    .sync((holder, viewer) -> holder == viewer,
                            ByteBufCodecs.fromCodecWithRegistries(PlayerProtectionData.CODEC))
                    .build());

    private ModAttachments() {
    }
}
