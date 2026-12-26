package net.n1zy;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import net.n1zy.entrypoint.CommonEntrypoint;
import net.n1zy.log.DeepslateLogger;

public class Deepslate implements ModInitializer {
	public static final String MOD_ID = "deepslate";

	// Logger named after the mod id so log lines clearly show their origin.
	public static final DeepslateLogger LOGGER = new DeepslateLogger(MOD_ID);

	@Override
	public void onInitialize() {
		CommonEntrypoint.init();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
