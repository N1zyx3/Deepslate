package net.n1zy.fabric.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

import net.n1zy.client.config.DeepslateConfigScreen;

/**
 * Mod Menu integration that opens the YACL screen from the mod's config button.
 *
 * <p>Mod Menu is an optional dependency; the entrypoint is only used when Mod Menu is installed.
 */
public final class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return DeepslateConfigScreen::create;
	}
}
