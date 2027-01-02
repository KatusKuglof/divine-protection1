package com.divineprotection.client.keybind;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

/** Rebindable under Options, Controls. */
public final class ModKeyMappings {
    public static final KeyMapping OPEN_CODEX = key("codex", GLFW.GLFW_KEY_G);
    public static final KeyMapping ABILITY_MENU = key("ability_menu", GLFW.GLFW_KEY_R);
    public static final KeyMapping USE_ABILITY = key("use_ability", GLFW.GLFW_KEY_V);

    private static KeyMapping key(String name, int keyCode) {
        return new KeyMapping("key.divineprotection." + name, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, keyCode, "key.categories.divineprotection");
    }

    private ModKeyMappings() {
    }
}
