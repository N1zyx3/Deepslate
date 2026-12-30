package net.n1zy.fabric;

import net.fabricmc.api.ModInitializer;

import net.n1zy.Deepslate;
import net.n1zy.entrypoint.CommonEntrypoint;

/**
 * Fabric entrypoint. It only installs the platform adapter and delegates to
 * the shared initialization code.
 */
public final class DeepslateFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		Deepslate.setPlatform(new FabricPlatform());
		CommonEntrypoint.init();
	}
}
