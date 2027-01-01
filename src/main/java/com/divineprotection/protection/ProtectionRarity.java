package com.divineprotection.protection;

import net.minecraft.ChatFormatting;

/** Rarity tier and the colour used to show it. */
public enum ProtectionRarity {
    COMMON(ChatFormatting.WHITE),
    UNCOMMON(ChatFormatting.GREEN),
    RARE(ChatFormatting.AQUA),
    LEGENDARY(ChatFormatting.GOLD);

    private final ChatFormatting color;

    ProtectionRarity(ChatFormatting color) {
        this.color = color;
    }

    public ChatFormatting color() {
        return color;
    }
}
