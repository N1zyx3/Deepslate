package net.n1zy.fabric.client;

import net.fabricmc.api.ClientModInitializer;

import net.n1zy.client.entrypoint.ClientEntrypoint;

/**
 * Fabric client entrypoint.
 */
public final class DeepslateFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientEntrypoint.init();
	}
}
