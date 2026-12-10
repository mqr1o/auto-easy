package com.bali.autoeasy;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Settings saved to config/autoeasy.json. */
public final class AutoEasyConfig {
	public enum Mode {
		EASY("easy"),
		EZ("ez"),
		EZ_CAPS("EZ"),
		E_Z("E Z"),
		CUSTOM(null);

		private final String text;

		Mode(String text) {
			this.text = text;
		}

		/** The preset text, or null for CUSTOM. */
		public String text() {
			return text;
		}
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Path file;

	public boolean enabled = true;
	public Mode mode = Mode.EASY;
	public String customText = "easy";
	/** Rainbow (chroma) accents instead of gold in the settings screen. */
	public boolean rgb = false;

	private static AutoEasyConfig instance = new AutoEasyConfig();

	public static AutoEasyConfig get() {
		return instance;
	}

	/** The text that will be sent on the next respawn. */
	public String message() {
		String text = mode == Mode.CUSTOM || mode == null ? customText : mode.text();
		if (text == null) return "";
		return text.replace('\n', ' ').replace('\r', ' ').strip();
	}

	/** Loads settings from the loader's config folder. Each loader calls this once at startup. */
	public static void load(Path configDir) {
		file = configDir.resolve("autoeasy.json");
		if (Files.exists(file)) {
			try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
				AutoEasyConfig loaded = GSON.fromJson(reader, AutoEasyConfig.class);
				if (loaded != null) {
					if (loaded.mode == null) loaded.mode = Mode.EASY;
					if (loaded.customText == null) loaded.customText = "";
					instance = loaded;
				}
			} catch (Exception e) {
				AutoEasy.LOGGER.warn("Could not read {}, using defaults", file, e);
			}
		}
		save();
	}

	public static void save() {
		if (file == null) return;
		try {
			Files.createDirectories(file.getParent());
			try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
				GSON.toJson(instance, writer);
			}
		} catch (IOException e) {
			AutoEasy.LOGGER.warn("Could not save {}", file, e);
		}
	}
}
