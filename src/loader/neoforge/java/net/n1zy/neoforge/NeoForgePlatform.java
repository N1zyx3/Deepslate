package net.n1zy.neoforge;

import java.nio.file.Path;
import java.util.Optional;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;

import net.n1zy.Deepslate;
import net.n1zy.platform.Platform;

/**
 * NeoForge implementation of the loader-neutral platform services.
 */
public final class NeoForgePlatform implements Platform {
	@Override
	public Path configDir() {
		return FMLPaths.CONFIGDIR.get();
	}

	@Override
	public boolean isModLoaded(String modId) {
		return ModList.get().isLoaded(modId);
	}

	@Override
	public String modVersion() {
		Optional<? extends net.neoforged.fml.ModContainer> container = ModList.get().getModContainerById(Deepslate.MOD_ID);
		return container
				.map(mod -> mod.getModInfo().getVersion().toString())
				.orElse("unknown");
	}
}
