package net.n1zy.fabric;

import java.nio.file.Path;
import java.util.Optional;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import net.n1zy.Deepslate;
import net.n1zy.platform.Platform;

/**
 * Fabric implementation of the loader-neutral platform services.
 */
public final class FabricPlatform implements Platform {
	@Override
	public Path configDir() {
		return FabricLoader.getInstance().getConfigDir();
	}

	@Override
	public boolean isModLoaded(String modId) {
		return FabricLoader.getInstance().isModLoaded(modId);
	}

	@Override
	public String modVersion() {
		Optional<ModContainer> container = FabricLoader.getInstance().getModContainer(Deepslate.MOD_ID);
		return container
				.map(mod -> mod.getMetadata().getVersion().getFriendlyString())
				.orElse("unknown");
	}
}
