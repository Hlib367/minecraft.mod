package com.example.modminecraft.client;

import com.example.modminecraft.ModMinecraft;
import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Registers the HUD+ elements, the editor key, and the custom crosshair. */
public final class HudPlusClient {
	private static final KeyMapping EDITOR_KEY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
			"key.mod_minecraft.hud_editor",
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_RIGHT_SHIFT,
			KeyMapping.Category.MISC));

	private HudPlusClient() {
	}

	public static void register() {
		HudConfig.load();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			HudTracker.tick(client);
			HudElements.refresh();
			while (EDITOR_KEY.consumeClick()) {
				client.setScreen(new HudEditorScreen());
			}
		});

		HudElementRegistry.addLast(
				Identifier.fromNamespaceAndPath(ModMinecraft.MOD_ID, "hud_plus"),
				(context, tickCounter) -> renderAll(context));

		HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR,
				previous -> (context, tickCounter) -> renderCrosshair(context));
	}

	/** Draws every element at its saved position and scale, using the cached text. */
	static void renderAll(GuiGraphics context) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) {
			return;
		}
		for (HudElements.Element element : HudElements.ALL) {
			int[] pos = HudConfig.position(element.id());
			if (pos != null) {
				drawLines(context, HudElements.cached(element), pos[0], pos[1], HudConfig.scale(element.id()));
			}
		}
	}

	/** Draws a block of text lines at (x, y) with a translucent background, scaled by {@code scale}. */
	static void drawLines(GuiGraphics context, List<String> lines, int x, int y, float scale) {
		if (lines.isEmpty()) {
			return;
		}
		Minecraft client = Minecraft.getInstance();
		int width = 0;
		for (String line : lines) {
			width = Math.max(width, client.font.width(line));
		}
		int height = lines.size() * 10;
		context.pose().pushMatrix();
		context.pose().translate(x, y);
		context.pose().scale(scale, scale);
		context.fill(-2, -2, width + 2, height, HudConfig.opacity() << 24);
		int lineY = 0;
		for (String line : lines) {
			context.drawString(client.font, line, 0, lineY, 0xFFFFFFFF, true);
			lineY += 10;
		}
		context.pose().popMatrix();
	}

	private static void renderCrosshair(GuiGraphics context) {
		Minecraft client = Minecraft.getInstance();
		int cx = client.getWindow().getGuiScaledWidth() / 2;
		int cy = client.getWindow().getGuiScaledHeight() / 2;
		int color = 0xFFFFFFFF;
		context.fill(cx - 5, cy, cx + 6, cy + 1, color);
		context.fill(cx, cy - 5, cx + 1, cy + 6, color);
	}
}
