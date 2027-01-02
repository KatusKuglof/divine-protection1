package com.divineprotection.client.gui;

import com.divineprotection.DivineProtectionMod;
import com.divineprotection.ability.AbilityCooldownManager;
import com.divineprotection.client.keybind.ModKeyMappings;
import com.divineprotection.config.ProtectionConfig;
import com.divineprotection.player.PlayerDataManager;
import com.divineprotection.protection.DivineProtection;
import com.divineprotection.protection.ModProtections;
import com.divineprotection.protection.ProtectionCategory;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** The codex: a grid of every protection on the left and details of the selected one on the right. */
public final class CodexScreen extends Screen {
    private static final String KEY = "gui.divineprotection.";
    private static final ResourceLocation FONT =
            ResourceLocation.fromNamespaceAndPath(DivineProtectionMod.MOD_ID, "cinzel");

    private static final int GOLD = 0xFFE8C260;
    private static final int PURPLE = 0xFF7A4DC8;
    private static final int BLUE = 0xFF4D8CE0;
    private static final int TEXT = 0xFFE6E0F5;
    private static final int MUTED = 0xFF948AAE;

    private static final int COLUMNS = 3;
    private static final int SLOT = 30;
    private static final int STEP = 34;
    private static final int HEADER = 30;
    private static final int LINE = 11;

    private List<DivineProtection> entries = List.of();
    private DivineProtection selected;
    private int left;
    private int top;
    private int panelWidth;
    private int panelHeight;
    private int gridRowsScrolled;
    private int detailScroll;
    private int detailMaxScroll;

    public CodexScreen() {
        super(Component.translatable(KEY + "title"));
    }

    @Override
    protected void init() {
        entries = ModProtections.REGISTRY.stream()
                .sorted(Comparator.comparing(DivineProtection::rarity).reversed())
                .toList();
        if (selected == null && !entries.isEmpty()) {
            selected = entries.stream().filter(this::owns).findFirst().orElse(entries.get(0));
        }
        panelWidth = Math.min(400, width - 12);
        panelHeight = Math.min(232, height - 12);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        gridRowsScrolled = Mth.clamp(gridRowsScrolled, 0, maxGridScroll());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private boolean owns(DivineProtection protection) {
        return minecraft.player != null
                && PlayerDataManager.get(minecraft.player).protections().contains(protection.id());
    }

    private int visibleRows() {
        return Math.max(1, (panelHeight - HEADER - 12) / STEP);
    }

    private int maxGridScroll() {
        return Math.max(0, Mth.positiveCeilDiv(entries.size(), COLUMNS) - visibleRows());
    }

    private int detailLeft() {
        return left + 10 + COLUMNS * STEP + 8;
    }

    /** The protection in the grid under the mouse, or null. */
    private DivineProtection entryAt(double mouseX, double mouseY) {
        for (int i = 0; i < visibleRows() * COLUMNS; i++) {
            int index = gridRowsScrolled * COLUMNS + i;
            int x = left + 10 + (i % COLUMNS) * STEP;
            int y = top + HEADER + 6 + (i / COLUMNS) * STEP;
            if (index < entries.size() && mouseX >= x && mouseX < x + SLOT && mouseY >= y && mouseY < y + SLOT) {
                return entries.get(index);
            }
        }
        return null;
    }

    // Drawn as the background so that the vanilla blur stays behind the panel.
    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fillGradient(left, top, left + panelWidth, top + panelHeight, 0xF2140A26, 0xF2070C1F);
        drawMotes(graphics);
        graphics.renderOutline(left, top, panelWidth, panelHeight, GOLD);
        graphics.renderOutline(left + 2, top + 2, panelWidth - 4, panelHeight - 4, PURPLE);
        graphics.fillGradient(left + 8, top + HEADER - 2, left + panelWidth - 8, top + HEADER - 1, GOLD, BLUE);

        graphics.drawString(font, fancy(Component.translatable(KEY + "title")), left + 10, top + 10, GOLD);
        drawCount(graphics);
        drawGrid(graphics, mouseX, mouseY);
        graphics.fill(detailLeft() - 7, top + HEADER + 4, detailLeft() - 6, top + panelHeight - 8, PURPLE);
        drawDetails(graphics);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        DivineProtection hovered = entryAt(mouseX, mouseY);
        if (hovered != null) {
            graphics.renderTooltip(font, owns(hovered)
                    ? hovered.displayName()
                    : Component.translatable(KEY + "unknown"), mouseX, mouseY);
        }
    }

    private static MutableComponent fancy(MutableComponent text) {
        return text.withStyle(style -> style.withFont(FONT));
    }

    /** Small lights drifting upwards. Positions depend only on the time, so nothing is stored. */
    private void drawMotes(GuiGraphics graphics) {
        double seconds = Util.getMillis() / 1000.0;
        for (int i = 0; i < 28; i++) {
            double rise = (seconds * (0.02 + (i % 5) * 0.006) + i * 0.137) % 1.0;
            int x = left + 4 + (int) ((i * 0.618 % 1.0) * (panelWidth - 10) + Math.sin(seconds + i) * 3);
            int y = top + panelHeight - 5 - (int) (rise * (panelHeight - 10));
            int alpha = (int) (Math.sin(rise * Math.PI) * 130);
            int color = alpha << 24 | (i % 2 == 0 ? 0xA070FF : 0x60A8FF);
            int size = i % 7 == 0 ? 2 : 1;
            graphics.fill(x, y, x + size, y + size, color);
        }
    }

    private void drawCount(GuiGraphics graphics) {
        if (minecraft.player == null) {
            return;
        }
        Set<ResourceLocation> owned = PlayerDataManager.get(minecraft.player).protections();
        String limit = owned.contains(ModProtections.FICTION_SLAYER.getId())
                ? "\u221E"
                : String.valueOf(ProtectionConfig.maxProtections());
        Component text = Component.translatable(KEY + "count",
                PlayerDataManager.owned(minecraft.player).size(), limit);
        graphics.drawString(font, text, left + panelWidth - 10 - font.width(text), top + 11, TEXT);
    }

    private void drawGrid(GuiGraphics graphics, int mouseX, int mouseY) {
        DivineProtection hovered = entryAt(mouseX, mouseY);
        for (int i = 0; i < visibleRows() * COLUMNS; i++) {
            int index = gridRowsScrolled * COLUMNS + i;
            if (index >= entries.size()) {
                break;
            }
            DivineProtection protection = entries.get(index);
            int x = left + 10 + (i % COLUMNS) * STEP;
            int y = top + HEADER + 6 + (i / COLUMNS) * STEP;
            boolean owned = owns(protection);
            int rarity = 0xFF000000 | protection.rarity().color();

            graphics.fill(x, y, x + SLOT, y + SLOT, protection == hovered ? 0xFF33205A : 0xFF1D1236);
            graphics.renderOutline(x, y, SLOT, SLOT, owned ? rarity : 0xFF3D3358);
            // A small gem shows the rarity of locked protections too.
            graphics.fill(x + SLOT - 5, y + 2, x + SLOT - 2, y + 5, rarity);
            if (protection == selected) {
                int alpha = 150 + (int) (Math.sin(Util.getMillis() / 250.0) * 105);
                graphics.renderOutline(x - 1, y - 1, SLOT + 2, SLOT + 2, alpha << 24 | (GOLD & 0xFFFFFF));
            }
            drawIcon(graphics, protection, x + 3, y + 3, 24, owned);
        }
    }

    private void drawIcon(GuiGraphics graphics, DivineProtection protection, int x, int y, int size, boolean owned) {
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
            graphics.drawCenteredString(font, "?", x + size / 2, y + size / 2 - 4, MUTED);
        }
    }

    private record Row(FormattedCharSequence text, int color) {
    }

    private void wrap(List<Row> rows, Component text, int color, int width) {
        font.split(text, width).forEach(line -> rows.add(new Row(line, color)));
    }

    private static void gap(List<Row> rows) {
        rows.add(new Row(FormattedCharSequence.EMPTY, 0));
    }

    private List<Row> detailRows(DivineProtection protection, int width) {
        List<Row> rows = new ArrayList<>();
        boolean owned = owns(protection);
        String rarityKey = "rarity.divineprotection." + protection.rarity().name().toLowerCase(Locale.ROOT);
        int rarityColor = 0xFF000000 | protection.rarity().color();

        wrap(rows, fancy(owned ? protection.displayName() : Component.translatable(KEY + "unknown")),
                owned ? rarityColor : MUTED, width);
        wrap(rows, Component.translatable(rarityKey), rarityColor, width);
        gap(rows);
        if (!owned) {
            wrap(rows, Component.translatable(KEY + "locked").withStyle(ChatFormatting.ITALIC), MUTED, width);
            return rows;
        }

        MutableComponent tags = Component.translatable(
                KEY + "origin." + protection.origin().name().toLowerCase(Locale.ROOT));
        for (ProtectionCategory category : protection.categories()) {
            tags.append(" \u00B7 ").append(Component.translatable(
                    KEY + "category." + category.name().toLowerCase(Locale.ROOT)));
        }
        wrap(rows, tags, BLUE, width);
        gap(rows);
        wrap(rows, protection.description(), TEXT, width);
        gap(rows);
        wrap(rows, Component.translatable(
                Util.makeDescriptionId("protection", protection.id()) + ".details",
                protection.ability().details()), MUTED, width);

        int cooldown = protection.ability().cooldownTicks();
        LocalPlayer player = minecraft.player;
        if (cooldown > 0 && player != null) {
            gap(rows);
            wrap(rows, Component.translatable(KEY + "cooldown", time(cooldown)), GOLD, width);
            long remaining = AbilityCooldownManager.remaining(player, protection.id());
            wrap(rows, remaining == 0
                    ? Component.translatable(KEY + "ready")
                    : Component.translatable(KEY + "ready_in", time(remaining)),
                    remaining == 0 ? 0xFF6EE787 : 0xFFFF8A80, width);
        }
        return rows;
    }

    private static String time(long ticks) {
        long seconds = (ticks + 19) / 20;
        return seconds < 60 ? seconds + "s" : seconds / 60 + "m " + seconds % 60 + "s";
    }

    private void drawDetails(GuiGraphics graphics) {
        if (selected == null) {
            return;
        }
        int x = detailLeft();
        int y = top + HEADER + 6;
        int width = left + panelWidth - 10 - x;
        int viewHeight = panelHeight - HEADER - 14;
        drawIcon(graphics, selected, x, y, 32, owns(selected));

        List<Row> rows = detailRows(selected, width);
        int textTop = y + 36;
        int textHeight = viewHeight - 36;
        detailMaxScroll = Math.max(0, rows.size() * LINE - textHeight);
        detailScroll = Mth.clamp(detailScroll, 0, detailMaxScroll);

        graphics.enableScissor(x, textTop, x + width, textTop + textHeight);
        for (int i = 0; i < rows.size(); i++) {
            graphics.drawString(font, rows.get(i).text(), x, textTop + i * LINE - detailScroll, rows.get(i).color());
        }
        graphics.disableScissor();

        if (detailScroll < detailMaxScroll) {
            graphics.drawString(font, "\u25BC", left + panelWidth - 12, top + panelHeight - 12, GOLD);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        DivineProtection clicked = entryAt(mouseX, mouseY);
        if (button == 0 && clicked != null) {
            selected = clicked;
            detailScroll = 0;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int step = (int) Math.signum(scrollY);
        if (mouseX < detailLeft()) {
            gridRowsScrolled = Mth.clamp(gridRowsScrolled - step, 0, maxGridScroll());
        } else {
            detailScroll = Mth.clamp(detailScroll - step * LINE, 0, detailMaxScroll);
        }
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (ModKeyMappings.OPEN_CODEX.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
