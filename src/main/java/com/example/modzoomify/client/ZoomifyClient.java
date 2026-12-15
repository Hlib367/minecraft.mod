package com.example.modzoomify.client;

import net.fabricmc.api.ClientModInitializer;

public class ZoomifyClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ZoomState.register();
	}
}
