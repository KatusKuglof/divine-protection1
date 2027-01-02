package com.divineprotection.client.keybind;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

/** Rebindable under Options, Controls. */
public final class ModKeyMappings {
    public static final KeyMapping OPEN_CODEX = new KeyMapping("key.divineprotection.codex",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G,
            "key.categories.divineprotection");

    private ModKeyMappings() {
    }
}
