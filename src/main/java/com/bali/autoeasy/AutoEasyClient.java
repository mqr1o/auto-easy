package com.bali.autoeasy;

import com.bali.autoeasy.gui.AutoEasyScreen;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

/**
 * Auto Easy by BALI.
 * Sends "easy" (or your own text) in chat the moment you respawn,
 * whether you click Respawn or the server respawns you automatically.
 */
public class AutoEasyClient implements ClientModInitializer {
	public static final String MOD_ID = "autoeasy";
	public static final Logger LOGGER = LoggerFactory.getLogger("Auto Easy");

	/** Chat messages longer than this are rejected by the server. */
	private static final int MAX_CHAT_LENGTH = 256;
	/** Never send twice within this many ticks (1 second). */
	private static final int COOLDOWN_TICKS = 20;

	private static volatile boolean deathPending;
	private static volatile boolean sendPending;
	private static boolean openScreenPending;
	private static int cooldown;

	private static KeyMapping openKey;

	@Override
	public void onInitializeClient() {
		AutoEasyConfig.load();

		KeyMapping.Category category = new KeyMapping.Category(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.autoeasy.open", InputConstants.Type.KEYBOARD, InputConstants.KEY_B, category));

		ClientTickEvents.END_CLIENT_TICK.register(AutoEasyClient::tick);
		registerCommands();
		LOGGER.info("Auto Easy by BALI loaded");
	}

	/** Called when the server tells us the local player died. */
	public static void onDeath() {
		deathPending = true;
	}

	/** Called after the client finishes a respawn packet (also used for dimension changes). */
	public static void onRespawn() {
		if (deathPending) {
			deathPending = false;
			sendPending = true;
		}
	}

	private static void tick(Minecraft mc) {
		if (cooldown > 0) cooldown--;

		while (openKey.consumeClick()) {
			openScreenPending = true;
		}
		if (openScreenPending) {
			openScreenPending = false;
			mc.gui.setScreen(new AutoEasyScreen(mc.gui.screen()));
		}

		LocalPlayer player = mc.player;
		if (player == null) {
			deathPending = false;
			sendPending = false;
			return;
		}

		// Backup for servers that do not send the death packet: notice the player dying.
		if (player.isDeadOrDying()) {
			deathPending = true;
			return;
		}

		if (sendPending) {
			sendPending = false;
			sendMessage(player);
		}
	}

	private static void sendMessage(LocalPlayer player) {
		AutoEasyConfig config = AutoEasyConfig.get();
		if (!config.enabled || cooldown > 0) return;
		String text = config.message();
		if (text.isEmpty()) return;
		if (text.length() > MAX_CHAT_LENGTH) text = text.substring(0, MAX_CHAT_LENGTH);

		cooldown = COOLDOWN_TICKS;
		if (text.startsWith("/")) {
			player.connection.sendCommand(text.substring(1));
		} else {
			player.connection.sendChat(text);
		}
	}

	private static void registerCommands() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> dispatcher.register(
				literal("autoeasy")
						.executes(ctx -> {
							// The chat screen closes after a command runs, so open ours on the next tick.
							openScreenPending = true;
							return 1;
						})
						.then(literal("on").executes(ctx -> {
							AutoEasyConfig.get().enabled = true;
							AutoEasyConfig.save();
							ctx.getSource().sendFeedback(prefix("Auto Easy is §aON"));
							return 1;
						}))
						.then(literal("off").executes(ctx -> {
							AutoEasyConfig.get().enabled = false;
							AutoEasyConfig.save();
							ctx.getSource().sendFeedback(prefix("Auto Easy is §cOFF"));
							return 1;
						}))
						.then(literal("mode").then(argument("mode", StringArgumentType.word())
								.suggests((ctx, builder) -> {
									for (AutoEasyConfig.Mode m : AutoEasyConfig.Mode.values()) {
										builder.suggest(m.name().toLowerCase(Locale.ROOT));
									}
									return builder.buildFuture();
								})
								.executes(ctx -> {
									String name = StringArgumentType.getString(ctx, "mode").toUpperCase(Locale.ROOT);
									try {
										AutoEasyConfig.get().mode = AutoEasyConfig.Mode.valueOf(name);
									} catch (IllegalArgumentException e) {
										ctx.getSource().sendError(Component.literal("Modes: easy, ez, ez_caps, e_z, custom"));
										return 0;
									}
									AutoEasyConfig.save();
									ctx.getSource().sendFeedback(prefix("Will send: §f" + AutoEasyConfig.get().message()));
									return 1;
								})))
						.then(literal("text").then(argument("text", StringArgumentType.greedyString())
								.executes(ctx -> {
									AutoEasyConfig config = AutoEasyConfig.get();
									config.customText = StringArgumentType.getString(ctx, "text");
									config.mode = AutoEasyConfig.Mode.CUSTOM;
									AutoEasyConfig.save();
									ctx.getSource().sendFeedback(prefix("Will send: §f" + config.message()));
									return 1;
								})))
						.then(literal("rgb")
								.then(literal("on").executes(ctx -> setRgb(ctx.getSource(), true)))
								.then(literal("off").executes(ctx -> setRgb(ctx.getSource(), false))))
						.then(literal("preview").executes(ctx -> {
							AutoEasyConfig config = AutoEasyConfig.get();
							ctx.getSource().sendFeedback(prefix((config.enabled ? "§aON" : "§cOFF")
									+ "§7, will send: §f" + config.message()));
							return 1;
						}))));
	}

	private static int setRgb(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source, boolean on) {
		AutoEasyConfig.get().rgb = on;
		AutoEasyConfig.save();
		source.sendFeedback(prefix("RGB mode " + (on ? "§aON" : "§cOFF")));
		return 1;
	}

	private static Component prefix(String message) {
		return Component.literal("§6[Auto Easy] §7" + message);
	}
}
