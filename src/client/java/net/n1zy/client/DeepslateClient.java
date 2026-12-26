package net.n1zy.client;

import net.fabricmc.api.ClientModInitializer;

import net.n1zy.client.entrypoint.ClientEntrypoint;

public class DeepslateClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientEntrypoint.init();
	}
}
