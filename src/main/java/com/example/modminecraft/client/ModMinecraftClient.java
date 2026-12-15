package com.example.modminecraft.client;

import net.fabricmc.api.ClientModInitializer;

public class ModMinecraftClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		HudPlusClient.register();
		FullbrightState.register();
	}
}
