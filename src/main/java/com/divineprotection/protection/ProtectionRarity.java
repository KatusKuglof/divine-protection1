package com.divineprotection.protection;

/** Rarity tier and the RGB colour of its names. */
public enum ProtectionRarity {
    COMMON(0x55FF55),
    RARE(0x55FFFF),
    EPIC(0xB45CFF),
    LEGENDARY(0xFF8C00),
    MYTHICAL(0xFFFF55);

    private final int color;

    ProtectionRarity(int color) {
        this.color = color;
    }

    public int color() {
        return color;
    }
}
