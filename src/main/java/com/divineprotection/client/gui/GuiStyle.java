package com.divineprotection.client.gui;

import com.divineprotection.DivineProtectionMod;
import com.divineprotection.protection.DivineProtection;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

/** Colours, font and drawing shared by the two screens. */
final class GuiStyle {
    static final int GOLD = 0xFFE8C260;
    static final int PURPLE = 0xFF7A4DC8;
    static final int BLUE = 0xFF4D8CE0;
    static final int TEXT = 0xFFE6E0F5;
    static final int MUTED = 0xFF948AAE;
    static final int READY = 0xFF6EE787;
    static final int WAITING = 0xFFFF8A80;

    private static final ResourceLocation FONT =
            ResourceLocation.fromNamespaceAndPath(DivineProtectionMod.MOD_ID, "cinzel");

    /** Every piece of GUI text goes through here. Children of the result inherit the font. */
    static MutableComponent fancy(Component text) {
        return Component.empty().withStyle(style -> style.withFont(FONT)).append(text);
    }

    static String time(long ticks) {
        long seconds = (ticks + 19) / 20;
        return seconds < 60 ? seconds + "s" : seconds / 60 + "m " + seconds % 60 + "s";
    }

    static void panel(GuiGraphics graphics, int left, int top, int width, int height) {
        graphics.fillGradient(left, top, left + width, top + height, 0xF2140A26, 0xF2070C1F);
        motes(graphics, left, top, width, height);
        graphics.renderOutline(left, top, width, height, GOLD);
        graphics.renderOutline(left + 2, top + 2, width - 4, height - 4, PURPLE);
    }

    /** Small lights drifting upwards. Positions depend only on the time, so nothing is stored. */
    private static void motes(GuiGraphics graphics, int left, int top, int width, int height) {
        double seconds = Util.getMillis() / 1000.0;
        for (int i = 0; i < 28; i++) {
            double rise = (seconds * (0.02 + (i % 5) * 0.006) + i * 0.137) % 1.0;
            int x = left + 4 + (int) ((i * 0.618 % 1.0) * (width - 10) + Math.sin(seconds + i) * 3);
            int y = top + height - 5 - (int) (rise * (height - 10));
            int alpha = (int) (Math.sin(rise * Math.PI) * 130);
            int color = alpha << 24 | (i % 2 == 0 ? 0xA070FF : 0x60A8FF);
            int size = i % 7 == 0 ? 2 : 1;
            graphics.fill(x, y, x + size, y + size, color);
        }
    }

    /** Protections that are not owned are drawn as dark silhouettes. */
    static void icon(GuiGraphics graphics, Font font, DivineProtection protection, int x, int y, int size,
                     boolean owned) {
        ResourceLocation id = protection.id();
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(
                id.getNamespace(), "textures/gui/icon/" + id.getPath() + ".png");
        RenderSystem.enableBlend();
        if (!owned) {
            graphics.setColor(0.02F, 0.01F, 0.06F, 1.0F);
        }
        graphics.blit(texture, x, y, size, size, 0.0F, 0.0F, 16, 16, 16, 16);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        if (!owned) {
            graphics.drawCenteredString(font, fancy(Component.literal("?")), x + size / 2, y + size / 2 - 4, MUTED);
        }
    }

    private GuiStyle() {
    }
}
