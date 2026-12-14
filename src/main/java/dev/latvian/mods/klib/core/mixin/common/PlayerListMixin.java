package dev.latvian.mods.klib.core.mixin.common;

import com.llamalad7.mixinextras.sugar.Local;
import dev.latvian.mods.klib.core.api.KLibBridge;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(PlayerList.class)
public abstract class PlayerListMixin {
	@Shadow
	@Final
	private List<ServerPlayer> players;

	@Inject(method = "placeNewPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;invalidateStatus()V"))
	private void klib$placeNewPlayer(Connection connection, ServerPlayer player, CommonListenerCookie cookie, CallbackInfo ci) {
		KLibBridge.syncServerPlayer.apply(player, player.level(), 0);
	}

	@Inject(method = "respawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/PlayerList;sendPlayerPermissionLevel(Lnet/minecraft/server/level/ServerPlayer;)V"))
	private void klib$respawn(CallbackInfoReturnable<ServerPlayer> cir, @Local(name = "level") ServerLevel level, @Local(name = "player") ServerPlayer player) {
		KLibBridge.syncServerPlayer.apply(player, level, 2);
	}

	@Inject(method = "reloadResources", at = @At("RETURN"))
	private void klib$reloadResources(CallbackInfo ci) {
		for (var player : players) {
			KLibBridge.syncServerPlayer.apply(player, player.level(), 3);
		}
	}
}
