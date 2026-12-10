package com.bali.autoeasy.neoforge;

import com.bali.autoeasy.AutoEasy;
import com.bali.autoeasy.AutoEasyConfig;
import com.bali.autoeasy.gui.AutoEasyScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

/** NeoForge entry point for Auto Easy by BALI. */
@Mod(value = AutoEasy.MOD_ID, dist = Dist.CLIENT)
public class AutoEasyNeoForge {
	public AutoEasyNeoForge(IEventBus modBus, ModContainer container) {
		AutoEasyConfig.load(FMLPaths.CONFIGDIR.get());

		// "Config" button in the Mods list opens the black and gold screen.
		container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new AutoEasyScreen(parent));

		modBus.addListener(RegisterKeyMappingsEvent.class, event -> {
			event.registerCategory(AutoEasy.KEY_CATEGORY);
			event.register(AutoEasy.OPEN_KEY);
		});
		NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> AutoEasy.tick(Minecraft.getInstance()));
		NeoForge.EVENT_BUS.addListener(RegisterClientCommandsEvent.class, event ->
				event.getDispatcher().register(AutoEasy.<CommandSourceStack>command(
						(source, message) -> source.sendSuccess(() -> message, false))));

		AutoEasy.LOGGER.info("Auto Easy by BALI loaded (NeoForge)");
	}
}
