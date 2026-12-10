package com.bali.autoeasy.forge;

import com.bali.autoeasy.AutoEasy;
import com.bali.autoeasy.AutoEasyConfig;
import com.bali.autoeasy.gui.AutoEasyScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;

final class AutoEasyForgeClient {
	private AutoEasyForgeClient() {}

	static void init(FMLJavaModLoadingContext context) {
		AutoEasyConfig.load(FMLPaths.CONFIGDIR.get());

		// "Config" button in the Mods list opens the black and gold screen.
		context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
				() -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new AutoEasyScreen(parent)));

		KeyMapping.Category.register(AutoEasy.KEY_CATEGORY.id());
		RegisterKeyMappingsEvent.BUS.addListener(event -> event.register(AutoEasy.OPEN_KEY));
		TickEvent.ClientTickEvent.Post.BUS.addListener(event -> AutoEasy.tick(Minecraft.getInstance()));
		RegisterClientCommandsEvent.BUS.addListener(event ->
				event.getDispatcher().register(AutoEasy.<CommandSourceStack>command(
						(source, message) -> source.sendSuccess(() -> message, false))));

		AutoEasy.LOGGER.info("Auto Easy by BALI loaded (Forge)");
	}
}
