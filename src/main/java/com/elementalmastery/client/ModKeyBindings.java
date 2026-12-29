package com.elementalmastery.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public final class ModKeyBindings {

    private static final String CATEGORY = "key.categories.elementalmastery";

    public static final KeyMapping OPEN_TREE = create("open_tree", GLFW.GLFW_KEY_K);
    public static final KeyMapping POWER_1 = create("power_1", GLFW.GLFW_KEY_Z);
    public static final KeyMapping POWER_2 = create("power_2", GLFW.GLFW_KEY_X);
    public static final KeyMapping POWER_3 = create("power_3", GLFW.GLFW_KEY_C);

    private ModKeyBindings() {
    }

    private static KeyMapping create(String name, int key) {
        return new KeyMapping("key.elementalmastery." + name, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, key, CATEGORY);
    }
}
