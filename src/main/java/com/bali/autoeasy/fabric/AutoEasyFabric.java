package com.bali.autoeasy.fabric;

import com.bali.autoeasy.AutoEasy;
import com.bali.autoeasy.AutoEasyConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;

/** Fabric entry point for Auto Easy by BALI. */
public class AutoEasyFabric implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		AutoEasyConfig.load(FabricLoader.getInstance().getConfigDir());
		KeyMappingHelper.registerKeyMapping(AutoEasy.OPEN_KEY);
		ClientTickEvents.END_CLIENT_TICK.register(AutoEasy::tick);
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) ->
				dispatcher.register(AutoEasy.<FabricClientCommandSource>command(FabricClientCommandSource::sendFeedback)));
		AutoEasy.LOGGER.info("Auto Easy by BALI loaded (Fabric)");
	}
}
