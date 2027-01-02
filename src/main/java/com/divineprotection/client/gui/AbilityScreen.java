package com.divineprotection.client.gui;

import com.divineprotection.ability.AbilityCooldownManager;
import com.divineprotection.client.keybind.ModKeyMappings;
import com.divineprotection.network.AbilityActionPayload;
import com.divineprotection.player.PlayerDataManager;
import com.divineprotection.protection.DivineProtection;
import com.divineprotection.protection.ModProtections;
import com.divineprotection.protection.ProtectionCategory;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** Lists every active ability. Click one to bind it to the ability key, then use it from here or in game. */
public final class AbilityScreen extends Screen {
    private static final String KEY = "gui.divineprotection.";
    private static final int ROW = 34;
    private static final int PANEL_WIDTH = 260;

    private List<DivineProtection> abilities = List.of();
    private DivineProtection selected;
    private int left;
    private int top;
    private int panelHeight;
    private int scroll;

    public AbilityScreen() {
        super(Component.translatable(KEY + "abilities"));
    }

    @Override
    protected void init() {
        abilities = ModProtections.REGISTRY.stream()
                .filter(p -> p.categories().contains(ProtectionCategory.ACTIVE))
                .toList();
        if (minecraft.player != null) {
            selected = PlayerDataManager.selectedAbility(minecraft.player).orElse(null);
        }
        panelHeight = Math.min(height - 12, 62 + abilities.size() * ROW);
        left = (width - PANEL_WIDTH) / 2;
        top = (height - panelHeight) / 2;
        scroll = Mth.clamp(scroll, 0, Math.max(0, abilities.size() - visibleRows()));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int visibleRows() {
        return Math.max(1, (panelHeight - 62) / ROW);
    }

    private boolean owns(DivineProtection protection) {
        return minecraft.player != null
                && PlayerDataManager.get(minecraft.player).protections().contains(protection.id());
    }

    private DivineProtection rowAt(double mouseX, double mouseY) {
        int row = (int) Math.floor((mouseY - top - 30) / ROW);
        if (mouseX < left + 8 || mouseX >= left + PANEL_WIDTH - 8 || row < 0 || row >= visibleRows()
                || scroll + row >= abilities.size()) {
            return null;
        }
        return abilities.get(scroll + row);
    }

    private boolean onButton(double mouseX, double mouseY) {
        return mouseX >= left + 80 && mouseX < left + PANEL_WIDTH - 80
                && mouseY >= top + panelHeight - 26 && mouseY < top + panelHeight - 8;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        GuiStyle.panel(graphics, left, top, PANEL_WIDTH, panelHeight);
        graphics.drawCenteredString(font, GuiStyle.fancy(title), left + PANEL_WIDTH / 2, top + 11, GuiStyle.GOLD);

        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }
        for (int i = 0; i < visibleRows() && scroll + i < abilities.size(); i++) {
            drawRow(graphics, player, abilities.get(scroll + i), top + 30 + i * ROW, mouseX, mouseY);
        }

        boolean usable = selected != null && owns(selected)
                && AbilityCooldownManager.ready(player, selected.id());
        int buttonTop = top + panelHeight - 26;
        graphics.fill(left + 80, buttonTop, left + PANEL_WIDTH - 80, buttonTop + 18,
                usable && onButton(mouseX, mouseY) ? 0xFF4A2E80 : 0xFF241746);
        graphics.renderOutline(left + 80, buttonTop, PANEL_WIDTH - 160, 18, usable ? GuiStyle.GOLD : GuiStyle.MUTED);
        graphics.drawCenteredString(font, GuiStyle.fancy(Component.translatable(KEY + "activate")),
                left + PANEL_WIDTH / 2, buttonTop + 5, usable ? GuiStyle.GOLD : GuiStyle.MUTED);
    }

    private void drawRow(GuiGraphics graphics, LocalPlayer player, DivineProtection protection, int y,
                         int mouseX, int mouseY) {
        boolean owned = owns(protection);
        int x = left + 8;
        graphics.fill(x, y, left + PANEL_WIDTH - 8, y + ROW - 3,
                protection == rowAt(mouseX, mouseY) ? 0xFF33205A : 0xFF1D1236);
        if (protection == selected) {
            graphics.renderOutline(x, y, PANEL_WIDTH - 16, ROW - 3, GuiStyle.GOLD);
        }
        GuiStyle.icon(graphics, font, protection, x + 4, y + 3, 24, owned);

        Component name = owned ? protection.displayName() : Component.translatable(KEY + "unknown");
        // Long names are cut to the width of the row.
        graphics.drawString(font, font.split(GuiStyle.fancy(name), PANEL_WIDTH - 54).get(0), x + 34, y + 6,
                GuiStyle.MUTED);

        long remaining = AbilityCooldownManager.remaining(player, protection.id());
        Component status = !owned ? Component.translatable(KEY + "requires")
                : remaining == 0 ? Component.translatable(KEY + "ready")
                : Component.translatable(KEY + "ready_in", GuiStyle.time(remaining));
        int color = !owned ? GuiStyle.MUTED : remaining == 0 ? GuiStyle.READY : GuiStyle.WAITING;
        graphics.drawString(font, GuiStyle.fancy(status), x + 34, y + 18, color);
    }

    private void send(boolean activate) {
        if (selected != null && owns(selected)) {
            PacketDistributor.sendToServer(new AbilityActionPayload(selected.id(), activate));
            if (activate) {
                onClose();
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        DivineProtection row = rowAt(mouseX, mouseY);
        if (button == 0 && row != null && owns(row)) {
            selected = row;
            send(false);
            return true;
        }
        if (button == 0 && onButton(mouseX, mouseY) && selected != null && minecraft.player != null
                && AbilityCooldownManager.ready(minecraft.player, selected.id())) {
            send(true);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll = Mth.clamp(scroll - (int) Math.signum(scrollY), 0,
                Math.max(0, abilities.size() - visibleRows()));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (ModKeyMappings.ABILITY_MENU.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ENTER) {
            send(true);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
