package com.bali.autoeasy.gui;

import com.bali.autoeasy.AutoEasyConfig;
import com.bali.autoeasy.AutoEasyConfig.Mode;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Black and gold settings screen. Open with /autoeasy or the B key. */
public class AutoEasyScreen extends Screen {
	private static final int PANEL_W = 300;
	private static final int PANEL_H = 196;

	private final Screen parent;
	private EditBox customBox;
	private int left;
	private int top;

	public AutoEasyScreen(Screen parent) {
		super(Component.literal("Auto Easy"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		AutoEasyConfig config = AutoEasyConfig.get();
		left = (width - PANEL_W) / 2;
		top = (height - PANEL_H) / 2;
		int x = left + 16;
		int inner = PANEL_W - 32;

		// On / off
		addRenderableWidget(new GoldButton(x, top + 44, inner - 76, 20, toggleLabel(), () -> config.enabled, b -> {
			config.enabled = !config.enabled;
			b.setMessage(toggleLabel());
			AutoEasyConfig.save();
		}));

		// RGB (chroma) theme
		addRenderableWidget(new GoldButton(x + inner - 70, top + 44, 70, 20, Component.literal("RGB"), () -> config.rgb, b -> {
			config.rgb = !config.rgb;
			AutoEasyConfig.save();
		}));

		// Preset messages
		Mode[] presets = {Mode.EASY, Mode.EZ, Mode.EZ_CAPS, Mode.E_Z};
		int gap = 6;
		int chipW = (inner - gap * (presets.length - 1)) / presets.length;
		for (int i = 0; i < presets.length; i++) {
			Mode mode = presets[i];
			addRenderableWidget(new GoldButton(x + i * (chipW + gap), top + 84, chipW, 20,
					Component.literal(mode.text()), () -> config.mode == mode, b -> {
				config.mode = mode;
				AutoEasyConfig.save();
			}));
		}

		// Custom text
		addRenderableWidget(new GoldButton(x, top + 112, 64, 20, Component.literal("Custom"),
				() -> config.mode == Mode.CUSTOM, b -> {
			config.mode = Mode.CUSTOM;
			AutoEasyConfig.save();
			setFocused(customBox);
		}));
		customBox = new EditBox(font, x + 76, top + 118, inner - 82, 12, Component.literal("Custom text"));
		customBox.setBordered(false);
		customBox.setMaxLength(256);
		customBox.setTextColor(Theme.TEXT);
		customBox.setHint(Component.literal("Type your own message...").withColor(Theme.MUTED));
		customBox.setValue(config.customText);
		customBox.setResponder(text -> {
			config.customText = text;
			config.mode = Mode.CUSTOM;
		});
		addRenderableWidget(customBox);

		// Done
		addRenderableWidget(new GoldButton(left + PANEL_W / 2 - 50, top + PANEL_H - 30, 100, 20,
				Component.literal("Done"), () -> false, b -> onClose()));
	}

	private static Component toggleLabel() {
		return Component.literal(AutoEasyConfig.get().enabled ? "Auto Easy: ON" : "Auto Easy: OFF");
	}

	// 26.3 passes the mouse position; 26.4 does not. No @Override so both compile.
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		drawBackground(g);
	}

	public void extractBackground(GuiGraphicsExtractor g) {
		drawBackground(g);
	}

	private void drawBackground(GuiGraphicsExtractor g) {
		g.fill(0, 0, width, height, Theme.BACKGROUND);

		// Panel with a double gold frame
		g.fill(left, top, left + PANEL_W, top + PANEL_H, Theme.PANEL);
		g.outline(left, top, PANEL_W, PANEL_H, Theme.accent(left));
		g.outline(left + 3, top + 3, PANEL_W - 6, PANEL_H - 6, Theme.accentAlpha(left + 3, 0x66));

		// Text box frame
		int boxX = left + 16 + 72;
		int boxW = PANEL_W - 32 - 72;
		boolean active = AutoEasyConfig.get().mode == Mode.CUSTOM;
		g.fill(boxX, top + 112, boxX + boxW, top + 132, Theme.BLACK);
		g.outline(boxX, top + 112, boxW, 20, active ? Theme.accentSoft(boxX) : Theme.accentAlpha(boxX, 0x80));

		drawText(g);
	}

	/** Title, labels and preview. Drawn with the background; none of it sits under a button. */
	private void drawText(GuiGraphicsExtractor g) {
		int cx = left + PANEL_W / 2;

		g.centeredText(font, Component.literal("AUTO EASY").withStyle(s -> s.withBold(true)), cx, top + 12, Theme.accent(cx));
		g.centeredText(font, "by BALI  ·  Blitz Enterprises", cx, top + 26, Theme.MUTED);
		g.fill(left + 16, top + 37, left + PANEL_W - 16, top + 38, Theme.accentAlpha(left + 16, 0x88));

		g.text(font, "Message", left + 16, top + 72, Theme.accentSoft(left + 16));

		AutoEasyConfig config = AutoEasyConfig.get();
		String preview = config.message();
		if (preview.isEmpty()) preview = "(nothing)";
		String line = font.plainSubstrByWidth("On respawn: " + preview, PANEL_W - 32);
		g.centeredText(font, line, cx, top + 144, config.enabled ? Theme.TEXT : Theme.MUTED);
		g.centeredText(font, "Sends the moment you respawn", cx, top + 156, Theme.MUTED);
	}

	@Override
	public void onClose() {
		AutoEasyConfig.save();
		minecraft.gui.setScreen(parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
