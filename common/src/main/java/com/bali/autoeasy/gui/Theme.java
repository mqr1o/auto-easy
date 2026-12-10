package com.bali.autoeasy.gui;

/** BALI black and gold colors (ARGB). */
public final class Theme {
	public static final int BACKGROUND = 0xF2050505;
	public static final int PANEL = 0xFF121110;
	public static final int PANEL_HOVER = 0xFF1E1B15;
	public static final int GOLD = 0xFFD4AF37;
	public static final int SOFT_GOLD = 0xFFF0CF6A;
	public static final int TEXT = 0xFFF7F2E6;
	public static final int MUTED = 0xFFB3AA96;
	public static final int BLACK = 0xFF050505;
	public static final int GREEN = 0xFF7BD88F;
	public static final int RED = 0xFFE06C5F;

	/** Full chroma cycle length, in milliseconds. */
	private static final float CYCLE_MS = 4000f;

	/** Gold, or a moving rainbow when RGB mode is on. x shifts the hue so it flows across the screen. */
	public static int accent(int x) {
		if (!com.bali.autoeasy.AutoEasyConfig.get().rgb) return GOLD;
		float hue = (System.currentTimeMillis() % (long) CYCLE_MS) / CYCLE_MS - x / 600f;
		return 0xFF000000 | (java.awt.Color.HSBtoRGB(hue - (float) Math.floor(hue), 0.75f, 1f) & 0xFFFFFF);
	}

	/** Lighter accent for hover and highlights. */
	public static int accentSoft(int x) {
		if (!com.bali.autoeasy.AutoEasyConfig.get().rgb) return SOFT_GOLD;
		int c = accent(x);
		int r = (c >> 16 & 0xFF), g = (c >> 8 & 0xFF), b = (c & 0xFF);
		return 0xFF000000 | ((r + 255) / 2 << 16) | ((g + 255) / 2 << 8) | ((b + 255) / 2);
	}

	/** Accent with a custom alpha (0-255). */
	public static int accentAlpha(int x, int alpha) {
		return (alpha << 24) | (accent(x) & 0xFFFFFF);
	}

	private Theme() {}
}
