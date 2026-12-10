package com.bali.autoeasy.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** A flat black button with a gold border. Selected buttons are filled gold. */
public class GoldButton extends AbstractButton {
	private final Consumer<GoldButton> onPress;
	private final BooleanSupplier selected;

	public GoldButton(int x, int y, int width, int height, Component message,
			BooleanSupplier selected, Consumer<GoldButton> onPress) {
		super(x, y, width, height, message);
		this.selected = selected;
		this.onPress = onPress;
	}

	@Override
	public void onPress(InputWithModifiers input) {
		onPress.accept(this);
	}

	// Minecraft 26.3 passes the mouse position here; 26.4 does not. No @Override, so the
	// same code compiles against both and each version calls the one it knows.
	protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		draw(g);
	}

	protected void extractContents(GuiGraphicsExtractor g) {
		draw(g);
	}

	private void draw(GuiGraphicsExtractor g) {
		boolean isSelected = selected.getAsBoolean();
		boolean hot = isHovered() || isFocused();
		int x = getX(), y = getY(), w = getWidth(), h = getHeight();

		int fill = isSelected ? (hot ? Theme.accentSoft(x) : Theme.accent(x)) : (hot ? Theme.PANEL_HOVER : Theme.PANEL);
		g.fill(x, y, x + w, y + h, fill);
		g.outline(x, y, w, h, hot ? Theme.accentSoft(x) : Theme.accent(x));

		var font = Minecraft.getInstance().font;
		int textColor = isSelected ? Theme.BLACK : (hot ? Theme.accentSoft(x) : Theme.TEXT);
		int textX = x + (w - font.width(getMessage())) / 2;
		int textY = y + (h - font.lineHeight) / 2 + 1;
		// No shadow on gold, it smears dark text.
		g.text(font, getMessage(), textX, textY, textColor, !isSelected);
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
		defaultButtonNarrationText(output);
	}
}
