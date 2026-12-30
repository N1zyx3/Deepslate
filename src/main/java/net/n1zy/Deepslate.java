package net.n1zy;

import net.minecraft.resources.Identifier;

import net.n1zy.log.DeepslateLogger;
import net.n1zy.platform.Platform;

/**
 * Loader-neutral mod identity and platform access.
 *
 * <p>Loader entrypoints install a {@link Platform} implementation before
 * calling the shared initialization code.
 */
public final class Deepslate {
	public static final String MOD_ID = "deepslate";

	// Logger named after the mod id so log lines clearly show their origin.
	public static final DeepslateLogger LOGGER = new DeepslateLogger(MOD_ID);

	private static Platform platform;

	private Deepslate() {
	}

	public static void setPlatform(Platform value) {
		if (value == null) {
			throw new IllegalArgumentException("Platform must not be null");
		}
		platform = value;
	}

	public static Platform platform() {
		Platform value = platform;
		if (value == null) {
			throw new IllegalStateException("Deepslate platform is not initialized yet");
		}
		return value;
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
