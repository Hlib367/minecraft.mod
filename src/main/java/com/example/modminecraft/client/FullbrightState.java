package com.example.modminecraft.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

/** Fullbright on/off state. Toggled with G; not saved between sessions. */
public final class FullbrightState {
	private static boolean enabled = false;

	private static final KeyMapping TOGGLE_KEY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
			"key.mod_minecraft.fullbright",
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_G,
			KeyMapping.Category.MISC));

	private FullbrightState() {
	}

	public static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (TOGGLE_KEY.consumeClick()) {
				enabled = !enabled;
			}
		});
	}

	public static boolean isEnabled() {
		return enabled;
	}
}
