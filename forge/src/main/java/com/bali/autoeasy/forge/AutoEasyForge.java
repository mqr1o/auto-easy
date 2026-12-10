package com.bali.autoeasy.forge;

import com.bali.autoeasy.AutoEasy;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

/** Forge entry point for Auto Easy by BALI. Client only: does nothing on a server. */
@Mod(AutoEasy.MOD_ID)
public final class AutoEasyForge {
	public AutoEasyForge(FMLJavaModLoadingContext context) {
		if (FMLEnvironment.dist == Dist.CLIENT) {
			AutoEasyForgeClient.init(context);
		}
	}
}
