package com.example.modzoomify.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

/** Zoom key state: zoom is active while C is held. */
public final class ZoomState {
	private static KeyMapping zoomKey;

	private ZoomState() {
	}

	public static void register() {
		zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.mod_zoomify.zoom",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_C,
				KeyMapping.Category.MISC));
	}

	public static boolean isZooming() {
		return zoomKey != null && zoomKey.isDown();
	}
}
