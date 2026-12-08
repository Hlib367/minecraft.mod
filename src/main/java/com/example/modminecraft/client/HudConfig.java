package com.example.modminecraft.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Saved HUD settings as JSON. Each element stores {x, y, scalePercent}.
 * lowPerformance makes the HUD refresh its text less often to save CPU.
 */
public final class HudConfig {
	public static final int DEFAULT_OPACITY = 120;
	public static final int MIN_SCALE = 50;
	public static final int MAX_SCALE = 200;
	public static final int DEFAULT_SCALE = 100;
	public static final int OPACITY_STEP = 20;

	public static final String[] THEME_NAMES = {"Dark", "Light", "Blue"};
	private static final int[] THEME_BACKGROUND = {0x000000, 0xFFFFFF, 0x1E3A5F};
	private static final int[] THEME_TEXT = {0xFFFFFF, 0x000000, 0xFFFFFF};

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mod_minecraft_hud.json");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static final class Data {
		boolean low_performance = false;
		int opacity = DEFAULT_OPACITY;
		int theme = 0;
		Map<String, int[]> elements = new HashMap<>();
	}

	private static Data data = new Data();

	private HudConfig() {
	}

	public static void load() {
		data = new Data();
		for (HudElements.Element element : HudElements.ALL) {
			data.elements.put(element.id(), new int[] {element.defaultX(), element.defaultY(), DEFAULT_SCALE});
		}
		if (!Files.exists(FILE)) {
			return;
		}
		try (Reader reader = Files.newBufferedReader(FILE)) {
			Data saved = GSON.fromJson(reader, Data.class);
			if (saved != null) {
				data.low_performance = saved.low_performance;
				data.opacity = saved.opacity;
				data.theme = saved.theme;
				if (saved.elements != null) {
					for (Map.Entry<String, int[]> entry : saved.elements.entrySet()) {
						int[] value = entry.getValue();
						if (value != null && value.length >= 2) {
							int scale = value.length >= 3 ? clampScale(value[2]) : DEFAULT_SCALE;
							data.elements.put(entry.getKey(), new int[] {value[0], value[1], scale});
						}
					}
				}
			}
		} catch (IOException | RuntimeException e) {
			// A broken file just means the defaults are used.
		}
	}

	public static void save() {
		try (Writer writer = Files.newBufferedWriter(FILE)) {
			GSON.toJson(data, writer);
		} catch (IOException e) {
			// Failing to save is not fatal; the layout stays in memory for this session.
		}
	}

	/** Returns {x, y, scalePercent} for an element, or null if unknown. */
	public static int[] position(String id) {
		return data.elements.get(id);
	}

	public static void setPosition(String id, int x, int y) {
		int[] current = data.elements.get(id);
		int scale = current == null ? DEFAULT_SCALE : current[2];
		data.elements.put(id, new int[] {x, y, scale});
	}

	public static float scale(String id) {
		int[] pos = data.elements.get(id);
		return (pos == null ? DEFAULT_SCALE : pos[2]) / 100f;
	}

	public static void changeScale(String id, int deltaPercent) {
		int[] current = data.elements.get(id);
		if (current == null) {
			return;
		}
		current[2] = clampScale(current[2] + deltaPercent);
	}

	public static int opacity() {
		return data.opacity;
	}

	public static boolean lowPerformance() {
		return data.low_performance;
	}

	public static void toggleLowPerformance() {
		data.low_performance = !data.low_performance;
	}

	public static void changeOpacity(int delta) {
		data.opacity = Math.max(0, Math.min(255, data.opacity + delta));
	}

	public static void cycleTheme() {
		data.theme = (data.theme + 1) % THEME_NAMES.length;
	}

	public static String themeName() {
		return THEME_NAMES[theme()];
	}

	public static int backgroundRgb() {
		return THEME_BACKGROUND[theme()];
	}

	public static int textRgb() {
		return THEME_TEXT[theme()];
	}

	private static int theme() {
		return Math.floorMod(data.theme, THEME_NAMES.length);
	}

	private static int clampScale(int percent) {
		return Math.max(MIN_SCALE, Math.min(MAX_SCALE, percent));
	}
}
