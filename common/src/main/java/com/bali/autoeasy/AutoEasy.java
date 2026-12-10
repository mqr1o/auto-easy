package com.bali.autoeasy;

import com.bali.autoeasy.gui.AutoEasyScreen;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;
import java.util.function.BiConsumer;

/**
 * Auto Easy by BALI, shared by the Fabric, NeoForge and Forge versions.
 * Sends "easy" (or your own text) in chat the moment you respawn,
 * whether you click Respawn or the server respawns you automatically.
 */
public final class AutoEasy {
	public static final String MOD_ID = "autoeasy";
	public static final Logger LOGGER = LoggerFactory.getLogger("Auto Easy");

	/** Chat messages longer than this are rejected by the server. */
	private static final int MAX_CHAT_LENGTH = 256;
	/** Never send twice within this many ticks (1 second). */
	private static final int COOLDOWN_TICKS = 20;

	public static final KeyMapping.Category KEY_CATEGORY =
			new KeyMapping.Category(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
	/** Opens the settings screen. Each loader registers it. */
	public static final KeyMapping OPEN_KEY = new KeyMapping(
			"key.autoeasy.open", InputConstants.Type.KEYBOARD, InputConstants.KEY_B, KEY_CATEGORY);

	private static volatile boolean deathPending;
	private static volatile boolean sendPending;
	private static boolean openScreenPending;
	private static int cooldown;

	private AutoEasy() {}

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

	/** Each loader calls this at the end of every client tick. */
	public static void tick(Minecraft mc) {
		if (cooldown > 0) cooldown--;

		while (OPEN_KEY.consumeClick()) {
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

	/**
	 * The /autoeasy client command, for any loader's command source.
	 * feedback shows a message to the player.
	 */
	public static <S> LiteralArgumentBuilder<S> command(BiConsumer<S, Component> feedback) {
		return LiteralArgumentBuilder.<S>literal("autoeasy")
				.executes(ctx -> {
					// The chat screen closes after a command runs, so open ours on the next tick.
					openScreenPending = true;
					return 1;
				})
				.then(LiteralArgumentBuilder.<S>literal("on").executes(ctx -> {
					AutoEasyConfig.get().enabled = true;
					AutoEasyConfig.save();
					feedback.accept(ctx.getSource(), prefix("Auto Easy is §aON"));
					return 1;
				}))
				.then(LiteralArgumentBuilder.<S>literal("off").executes(ctx -> {
					AutoEasyConfig.get().enabled = false;
					AutoEasyConfig.save();
					feedback.accept(ctx.getSource(), prefix("Auto Easy is §cOFF"));
					return 1;
				}))
				.then(LiteralArgumentBuilder.<S>literal("mode").then(RequiredArgumentBuilder.<S, String>argument("mode", StringArgumentType.word())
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
								feedback.accept(ctx.getSource(), prefix("§cModes: easy, ez, ez_caps, e_z, custom"));
								return 0;
							}
							AutoEasyConfig.save();
							feedback.accept(ctx.getSource(), prefix("Will send: §f" + AutoEasyConfig.get().message()));
							return 1;
						})))
				.then(LiteralArgumentBuilder.<S>literal("text").then(RequiredArgumentBuilder.<S, String>argument("text", StringArgumentType.greedyString())
						.executes(ctx -> {
							AutoEasyConfig config = AutoEasyConfig.get();
							config.customText = StringArgumentType.getString(ctx, "text");
							config.mode = AutoEasyConfig.Mode.CUSTOM;
							AutoEasyConfig.save();
							feedback.accept(ctx.getSource(), prefix("Will send: §f" + config.message()));
							return 1;
						})))
				.then(LiteralArgumentBuilder.<S>literal("rgb")
						.then(LiteralArgumentBuilder.<S>literal("on").executes(ctx -> setRgb(feedback, ctx.getSource(), true)))
						.then(LiteralArgumentBuilder.<S>literal("off").executes(ctx -> setRgb(feedback, ctx.getSource(), false))))
				.then(LiteralArgumentBuilder.<S>literal("preview").executes(ctx -> {
					AutoEasyConfig config = AutoEasyConfig.get();
					feedback.accept(ctx.getSource(), prefix((config.enabled ? "§aON" : "§cOFF")
							+ "§7, will send: §f" + config.message()));
					return 1;
				}));
	}

	private static <S> int setRgb(BiConsumer<S, Component> feedback, S source, boolean on) {
		AutoEasyConfig.get().rgb = on;
		AutoEasyConfig.save();
		feedback.accept(source, prefix("RGB mode " + (on ? "§aON" : "§cOFF")));
		return 1;
	}

	private static Component prefix(String message) {
		return Component.literal("§6[Auto Easy] §7" + message);
	}
}
