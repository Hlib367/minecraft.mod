package com.example.modminecraft.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Drag HUD elements to move them (snaps to a 10px grid), and use the mouse wheel
 * over an element to scale it. Saves on close.
 */
public class HudEditorScreen extends Screen {
	private static final int GRID = 10;
	private static final int SCALE_STEP = 10;

	private HudElements.Element dragging = null;
	private int grabOffsetX;
	private int grabOffsetY;

	public HudEditorScreen() {
		super(Component.literal("HUD Editor"));
	}

	@Override
	public void render(GuiGraphics context, int mouseX, int mouseY, float partialTick) {
		context.fill(0, 0, this.width, this.height, 0x66000000);
		for (HudElements.Element element : HudElements.ALL) {
			int[] pos = HudConfig.position(element.id());
			if (pos == null) {
				continue;
			}
			List<String> lines = HudElements.cached(element);
			List<Identifier> icons = HudElements.cachedIcons(element);
			float scale = HudConfig.scale(element.id());
			HudPlusClient.drawLines(context, lines.isEmpty() ? List.of(element.id()) : lines, icons,
					pos[0], pos[1], scale);

			int[] box = bounds(element, pos, lines, scale);
			context.renderOutline(box[0], box[1], box[2], box[3], 0xFF55FFFF);
			context.drawString(this.font, Math.round(scale * 100) + "%", box[0], box[1] - 10, 0xFF55FFFF, true);
		}
		context.drawCenteredString(this.font,
				"Drag to move. Scroll over an element to resize. Press Esc to save.",
				this.width / 2, 4, 0xFFFFFFFF);
		context.drawCenteredString(this.font,
				"[ ] opacity " + HudConfig.opacity() + "   T theme: " + HudConfig.themeName()
						+ "   L low performance: " + (HudConfig.lowPerformance() ? "on" : "off"),
				this.width / 2, 14, 0xFFFFFFFF);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() != 0) {
			return super.mouseClicked(event, doubleClick);
		}
		HudElements.Element hit = elementAt(event.x(), event.y());
		if (hit != null) {
			int[] pos = HudConfig.position(hit.id());
			dragging = hit;
			grabOffsetX = (int) event.x() - pos[0];
			grabOffsetY = (int) event.y() - pos[1];
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (dragging == null || event.button() != 0) {
			return super.mouseDragged(event, dragX, dragY);
		}
		int x = snap((int) event.x() - grabOffsetX);
		int y = snap((int) event.y() - grabOffsetY);
		HudConfig.setPosition(dragging.id(), Math.max(0, x), Math.max(0, y));
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = null;
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		HudElements.Element hit = elementAt(mouseX, mouseY);
		if (hit != null && scrollY != 0) {
			HudConfig.changeScale(hit.id(), scrollY > 0 ? SCALE_STEP : -SCALE_STEP);
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		switch (event.input()) {
			case GLFW.GLFW_KEY_LEFT_BRACKET -> HudConfig.changeOpacity(-HudConfig.OPACITY_STEP);
			case GLFW.GLFW_KEY_RIGHT_BRACKET -> HudConfig.changeOpacity(HudConfig.OPACITY_STEP);
			case GLFW.GLFW_KEY_T -> HudConfig.cycleTheme();
			case GLFW.GLFW_KEY_L -> HudConfig.toggleLowPerformance();
			default -> {
				return super.keyPressed(event);
			}
		}
		return true;
	}

	@Override
	public void onClose() {
		HudConfig.save();
		super.onClose();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private HudElements.Element elementAt(double x, double y) {
		for (HudElements.Element element : HudElements.ALL) {
			int[] pos = HudConfig.position(element.id());
			if (pos == null) {
				continue;
			}
			int[] box = bounds(element, pos, HudElements.cached(element), HudConfig.scale(element.id()));
			if (x >= box[0] && x < box[0] + box[2] && y >= box[1] && y < box[1] + box[3]) {
				return element;
			}
		}
		return null;
	}

	private static int snap(int value) {
		return Math.round(value / (float) GRID) * GRID;
	}

	/** Outline of an element on screen (x, y, width, height), after scaling. */
	private int[] bounds(HudElements.Element element, int[] pos, List<String> lines, float scale) {
		Minecraft client = Minecraft.getInstance();
		int width = 0;
		for (String line : lines.isEmpty() ? List.of(element.id()) : lines) {
			width = Math.max(width, client.font.width(line));
		}
		int height = Math.max(1, lines.size()) * 10;
		return new int[] {
			pos[0] - 2,
			pos[1] - 2,
			Math.round((width + 4) * scale),
			Math.round((height + 2) * scale)
		};
	}
}
