package net.n1zy.entrypoint;

import net.n1zy.Deepslate;
import net.n1zy.config.DeepslateConfig;

/**
 * Platform-independent common initialization.
 *
 * <p>Loader-specific entrypoints (currently Fabric's {@code ModInitializer})
 * only delegate here, so the core logic is not tied to a loader API.
 */
public final class CommonEntrypoint {
	private CommonEntrypoint() {
	}

	public static void init() {
		// YACL reads (or creates) config/deepslate.json5 before anything uses the config.
		DeepslateConfig.reload();
		DeepslateConfig config = DeepslateConfig.get();

		Deepslate.LOGGER.debug("Configuration loaded: enabled={}, debugLogging={}", config.enabled, config.debugLogging);

		if (DeepslateConfig.isEnabled()) {
			Deepslate.LOGGER.info("Deepslate initialized");
		}
	}
}
