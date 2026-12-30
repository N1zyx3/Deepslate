package net.n1zy.neoforge.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

import net.n1zy.Deepslate;
import net.n1zy.client.entrypoint.ClientEntrypoint;

/**
 * NeoForge client entrypoint.
 */
@EventBusSubscriber(modid = Deepslate.MOD_ID, value = Dist.CLIENT)
public final class DeepslateNeoForgeClient {
	private DeepslateNeoForgeClient() {
	}

	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
		ClientEntrypoint.init();
	}
}
