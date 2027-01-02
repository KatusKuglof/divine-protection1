package com.divineprotection.client;

import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** A fading message just below the crosshair. Unlike a vanilla subtitle it wraps. */
public final class ScreenMessageClient {
    private static final int DURATION_TICKS = 110;
    private static final int FADE_TICKS = 20;
    private static final float SCALE = 1.5F;

    private static Component message = Component.empty();
    private static int ticksLeft;

    public static void show(Component text) {
        message = text;
        ticksLeft = DURATION_TICKS;
    }

    static void tick() {
        if (ticksLeft > 0) {
            ticksLeft--;
        }
    }

    static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        int alpha = Math.min(255, ticksLeft * 255 / FADE_TICKS);
        // Text with an alpha below 4 would be drawn fully opaque.
        if (alpha < 8 || minecraft.options.hideGui) {
            return;
        }
        Font font = minecraft.font;
        List<FormattedCharSequence> lines = font.split(message, (int) ((graphics.guiWidth() - 20) / SCALE));
        graphics.pose().pushPose();
        graphics.pose().translate(graphics.guiWidth() / 2.0F, graphics.guiHeight() / 2.0F + 20, 0);
        graphics.pose().scale(SCALE, SCALE, 1);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), -font.width(lines.get(i)) / 2, i * 11,
                    alpha << 24 | 0xFFFFFF);
        }
        graphics.pose().popPose();
    }

    private ScreenMessageClient() {
    }
}
