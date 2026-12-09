package com.bali.autoeasy.test;

import com.bali.autoeasy.AutoEasyConfig;
import com.bali.autoeasy.AutoEasyConfig.Mode;
import com.bali.autoeasy.gui.AutoEasyScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.client.gui.screens.DeathScreen;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Plays real deaths in a test world and checks what the server receives in chat. */
public class AutoEasyGameTest implements FabricClientGameTest {
	private final List<String> chat = new CopyOnWriteArrayList<>();

	@Override
	public void runTest(ClientGameTestContext context) {
		ServerMessageEvents.CHAT_MESSAGE.register((message, sender, params) -> chat.add(message.signedContent()));
		context.runOnClient(mc -> {
			AutoEasyConfig config = AutoEasyConfig.get();
			config.enabled = true;
			config.mode = Mode.EASY;
		});

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();

			// 1. Die and click the Respawn button.
			world.getServer().runCommand("kill @a");
			context.waitForScreen(DeathScreen.class);
			context.takeScreenshot("autoeasy-1-death-screen");
			check(chat.isEmpty(), "nothing should be sent while dead, got " + chat);
			context.clickScreenButton("deathScreen.respawn");
			context.waitFor(mc -> chat.size() >= 1, 100);
			check(chat.get(0).equals("easy"), "expected 'easy' after clicking Respawn, got " + chat);
			context.waitTicks(10);
			context.takeScreenshot("autoeasy-2-chat-after-respawn");

			// 2. Automatic respawn with custom text.
			context.runOnClient(mc -> {
				AutoEasyConfig config = AutoEasyConfig.get();
				config.mode = Mode.CUSTOM;
				config.customText = "gg ez - by BALI";
			});
			world.getServer().runCommand("gamerule immediate_respawn true");
			context.waitTicks(30);
			world.getServer().runCommand("kill @a");
			context.waitFor(mc -> chat.size() >= 2, 100);
			check(chat.get(1).equals("gg ez - by BALI"), "expected custom text on auto respawn, got " + chat);

			// 3. Other presets.
			context.runOnClient(mc -> AutoEasyConfig.get().mode = Mode.E_Z);
			context.waitTicks(30);
			world.getServer().runCommand("kill @a");
			context.waitFor(mc -> chat.size() >= 3, 100);
			check(chat.get(2).equals("E Z"), "expected 'E Z', got " + chat);

			// 4. Changing dimension is a respawn packet too, but not a death: nothing should send.
			context.waitTicks(30);
			world.getServer().runCommand("execute in minecraft:the_nether run tp @a 0 100 0");
			context.waitTicks(60);
			check(chat.size() == 3, "dimension change should not send, got " + chat);

			// 5. Turned off: nothing should send.
			context.runOnClient(mc -> AutoEasyConfig.get().enabled = false);
			world.getServer().runCommand("kill @a");
			context.waitTicks(60);
			check(chat.size() == 3, "disabled mod should not send, got " + chat);

			// Settings screen, in game.
			context.runOnClient(mc -> {
				AutoEasyConfig config = AutoEasyConfig.get();
				config.enabled = true;
				config.mode = Mode.EASY;
				config.customText = "gg ez - by BALI";
			});
			context.setScreen(() -> new AutoEasyScreen(null));
			context.waitTicks(5);
			context.takeScreenshot("autoeasy-3-settings");
			context.runOnClient(mc -> AutoEasyConfig.get().rgb = true);
			context.waitTicks(5);
			context.takeScreenshot("autoeasy-4-settings-rgb");
			context.runOnClient(mc -> AutoEasyConfig.get().rgb = false);
			context.setScreen(() -> null);
		}
		System.out.println("AUTOEASY TEST PASSED: " + chat);
	}

	private static void check(boolean ok, String message) {
		if (!ok) throw new AssertionError("Auto Easy test failed: " + message);
	}
}
