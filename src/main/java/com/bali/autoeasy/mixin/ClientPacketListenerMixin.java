package com.bali.autoeasy.mixin;

import com.bali.autoeasy.AutoEasyClient;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
	/** The server only sends this packet to the player who died. */
	@Inject(method = "handlePlayerCombatKill", at = @At("TAIL"))
	private void autoeasy$onDeath(ClientboundPlayerCombatKillPacket packet, CallbackInfo ci) {
		AutoEasyClient.onDeath();
	}

	/** Runs after you click Respawn or the server respawns you automatically. */
	@Inject(method = "handleRespawn", at = @At("TAIL"))
	private void autoeasy$onRespawn(ClientboundRespawnPacket packet, CallbackInfo ci) {
		AutoEasyClient.onRespawn();
	}
}
