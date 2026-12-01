package com.example.modminecraft.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;

/** Per-tick state for HUD counters that need history (BPS and CPS). */
public final class HudTracker {
	private static final long CPS_WINDOW_MS = 1000L;

	private static Vec3 lastPos = null;
	private static double bps = 0.0;
	private static boolean prevLeft = false;
	private static boolean prevRight = false;
	private static final Deque<Long> clicks = new ArrayDeque<>();

	private HudTracker() {
	}

	public static void tick(Minecraft client) {
		if (client.player == null) {
			lastPos = null;
			bps = 0.0;
			clicks.clear();
			return;
		}

		Vec3 pos = client.player.position();
		if (lastPos != null) {
			bps = pos.distanceTo(lastPos) * 20.0;
		}
		lastPos = pos;

		boolean left = client.options.keyAttack.isDown();
		boolean right = client.options.keyUse.isDown();
		long now = System.currentTimeMillis();
		if (left && !prevLeft || right && !prevRight) {
			clicks.addLast(now);
		}
		prevLeft = left;
		prevRight = right;
	}

	public static double bps() {
		return bps;
	}

	public static int cps() {
		long cutoff = System.currentTimeMillis() - CPS_WINDOW_MS;
		while (!clicks.isEmpty() && clicks.peekFirst() < cutoff) {
			clicks.pollFirst();
		}
		return clicks.size();
	}
}
