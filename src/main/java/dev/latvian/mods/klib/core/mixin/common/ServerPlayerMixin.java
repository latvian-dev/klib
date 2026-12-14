package dev.latvian.mods.klib.core.mixin.common;

import com.llamalad7.mixinextras.sugar.Local;
import dev.latvian.mods.klib.core.api.KLibBridge;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.portal.TeleportTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
	@Inject(method = "teleport(Lnet/minecraft/world/level/portal/TeleportTransition;)Lnet/minecraft/server/level/ServerPlayer;", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/PlayerList;sendLevelInfo(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/server/level/ServerLevel;)V"))
	private void klib$teleport(TeleportTransition transition, CallbackInfoReturnable<ServerPlayer> cir, @Local(name = "newLevel") ServerLevel newLevel) {
		KLibBridge.syncServerPlayer.apply((ServerPlayer) (Object) this, newLevel, 1);
	}
}
