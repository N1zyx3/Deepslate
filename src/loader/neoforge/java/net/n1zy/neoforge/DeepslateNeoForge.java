package net.n1zy.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

import net.n1zy.Deepslate;
import net.n1zy.entrypoint.CommonEntrypoint;

/**
 * NeoForge entrypoint. It only installs the platform adapter and delegates to
 * the shared initialization code.
 */
@Mod(Deepslate.MOD_ID)
public final class DeepslateNeoForge {
	public DeepslateNeoForge(IEventBus modEventBus, ModContainer modContainer) {
		Deepslate.setPlatform(new NeoForgePlatform());
		CommonEntrypoint.init();
	}
}
