package com.bali.autoeasy.fabric;

import com.bali.autoeasy.gui.AutoEasyScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Settings button in Mod Menu (and Lunar Client's mod list). Only loaded when Mod Menu is installed. */
public class AutoEasyModMenu implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return AutoEasyScreen::new;
	}
}
