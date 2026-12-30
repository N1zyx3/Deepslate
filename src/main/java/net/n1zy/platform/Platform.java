package net.n1zy.platform;

import java.nio.file.Path;

/**
 * Loader-neutral services used by shared code.
 *
 * <p>Shared sources must not import loader APIs directly; every loader adapter
 * implements this interface instead.
 */
public interface Platform {
	/**
	 * Directory where the loader expects mod configuration files.
	 */
	Path configDir();

	/**
	 * Whether another mod with the given id is currently present.
	 */
	boolean isModLoaded(String modId);

	/**
	 * Version string of this mod as reported by the loader.
	 */
	String modVersion();
}
