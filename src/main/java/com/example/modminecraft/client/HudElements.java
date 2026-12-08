package com.example.modminecraft.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Every HUD+ element: its id, default position, and the text lines it shows. */
public final class HudElements {
	public record Element(String id, int defaultX, int defaultY,
			Supplier<List<String>> lines, Supplier<List<Identifier>> icons) {
		public Element(String id, int defaultX, int defaultY, Supplier<List<String>> lines) {
			this(id, defaultX, defaultY, lines, () -> List.of());
		}
	}

	public static final List<Element> ALL = List.of(
			new Element("fps", 4, 4, () -> List.of("FPS: " + Minecraft.getInstance().getFps())),
			new Element("ping", 4, 14, HudElements::ping),
			new Element("cps", 4, 24, () -> List.of("CPS: " + HudTracker.cps())),
			new Element("bps", 4, 34, () -> List.of(String.format("BPS: %.1f", HudTracker.bps()))),
			new Element("coords", 4, 44, HudElements::coords),
			new Element("direction", 4, 54, HudElements::direction),
			new Element("biome", 4, 64, HudElements::biome),
			new Element("clock", 4, 74, HudElements::clock),
			new Element("keystrokes", 4, 84, HudElements::keystrokes),
			new Element("armor", 4, 124, HudElements::armor),
			new Element("held_durability", 4, 184, HudElements::heldDurability),
			new Element("effects", 4, 194, HudElements::effects, HudElements::effectIcons),
			new Element("counters", 4, 224, HudElements::counters));

	private static final Map<String, List<String>> CACHE = new HashMap<>();
	private static final Map<String, List<Identifier>> ICON_CACHE = new HashMap<>();
	private static int tickCounter = 0;

	private HudElements() {
	}

	/** Rebuilds the text of every element. Runs once per tick (every 10 ticks in low-performance mode). */
	public static void refresh() {
		int interval = HudConfig.lowPerformance() ? 10 : 1;
		if (tickCounter++ % interval != 0) {
			return;
		}
		for (Element element : ALL) {
			CACHE.put(element.id(), element.lines().get());
			ICON_CACHE.put(element.id(), element.icons().get());
		}
	}

	/** Last text built for an element; empty until the first refresh. */
	public static List<String> cached(Element element) {
		return CACHE.getOrDefault(element.id(), List.of());
	}

	/** Icons matching the cached lines, one per line; empty if the element has none. */
	public static List<Identifier> cachedIcons(Element element) {
		return ICON_CACHE.getOrDefault(element.id(), List.of());
	}

	private static List<String> ping() {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || client.getConnection() == null) {
			return List.of();
		}
		var info = client.getConnection().getPlayerInfo(client.player.getUUID());
		return info == null ? List.of() : List.of("Ping: " + info.getLatency() + " ms");
	}

	private static List<String> coords() {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) {
			return List.of();
		}
		BlockPos pos = client.player.blockPosition();
		return List.of("XYZ: " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
	}

	private static List<String> direction() {
		Minecraft client = Minecraft.getInstance();
		return client.player == null ? List.of() : List.of("Facing: " + client.player.getDirection().getName());
	}

	private static List<String> biome() {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || client.level == null) {
			return List.of();
		}
		String name = client.level.getBiome(client.player.blockPosition()).unwrapKey()
				.map(key -> key.identifier().getPath()).orElse("unknown");
		return List.of("Biome: " + name);
	}

	private static List<String> clock() {
		Minecraft client = Minecraft.getInstance();
		if (client.level == null) {
			return List.of();
		}
		long dayTime = client.level.getDayTime() % 24000L;
		int hours = (int) ((dayTime / 1000 + 6) % 24);
		int minutes = (int) ((dayTime % 1000) * 60 / 1000);
		return List.of(String.format("Time: %02d:%02d", hours, minutes));
	}

	private static List<String> keystrokes() {
		Minecraft client = Minecraft.getInstance();
		if (client.options == null) {
			return List.of();
		}
		var o = client.options;
		return List.of(
				"W" + mark(o.keyUp.isDown()) + " A" + mark(o.keyLeft.isDown())
						+ " S" + mark(o.keyDown.isDown()) + " D" + mark(o.keyRight.isDown()),
				"Jump" + mark(o.keyJump.isDown())
						+ " LMB" + mark(o.keyAttack.isDown()) + " RMB" + mark(o.keyUse.isDown()));
	}

	private static String mark(boolean down) {
		return down ? "*" : "";
	}

	private static List<String> armor() {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) {
			return List.of();
		}
		List<String> lines = new ArrayList<>();
		for (EquipmentSlot slot : new EquipmentSlot[] {
				EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET }) {
			ItemStack stack = client.player.getItemBySlot(slot);
			if (!stack.isEmpty()) {
				lines.add(slot.getName() + ": " + durability(stack));
			}
		}
		return lines;
	}

	private static List<String> heldDurability() {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) {
			return List.of();
		}
		ItemStack stack = client.player.getMainHandItem();
		return stack.isEmpty() ? List.of() : List.of("Held: " + durability(stack));
	}

	private static String durability(ItemStack stack) {
		if (!stack.isDamageableItem()) {
			return stack.getHoverName().getString();
		}
		return (stack.getMaxDamage() - stack.getDamageValue()) + "/" + stack.getMaxDamage();
	}

	private static List<String> effects() {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) {
			return List.of();
		}
		List<String> lines = new ArrayList<>();
		client.player.getActiveEffects().forEach(effect -> lines.add(
				effect.getEffect().value().getDisplayName().getString()
						+ " " + (effect.getDuration() / 20) + "s"));
		return lines;
	}

	private static List<Identifier> effectIcons() {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) {
			return List.of();
		}
		List<Identifier> icons = new ArrayList<>();
		client.player.getActiveEffects().forEach(effect -> icons.add(Gui.getMobEffectSprite(effect.getEffect())));
		return icons;
	}

	private static List<String> counters() {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) {
			return List.of();
		}
		int totems = client.player.getInventory().countItem(Items.TOTEM_OF_UNDYING)
				+ (client.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING) ? 1 : 0);
		int arrows = client.player.getInventory().countItem(Items.ARROW);
		return List.of("Totems: " + totems, "Arrows: " + arrows);
	}
}
