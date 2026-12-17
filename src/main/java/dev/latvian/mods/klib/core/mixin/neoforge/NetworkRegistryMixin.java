package dev.latvian.mods.klib.core.mixin.neoforge;

import dev.latvian.mods.klib.core.api.KLibBridge;
import net.minecraft.network.Connection;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NetworkRegistry.class)
public abstract class NetworkRegistryMixin {
	@Inject(method = "hasChannel(Lnet/minecraft/network/Connection;Lnet/minecraft/network/ConnectionProtocol;Lnet/minecraft/resources/Identifier;)Z", at = @At("HEAD"), cancellable = true)
	private static void klib$hasChannel(Connection connection, ConnectionProtocol protocol, Identifier id, CallbackInfoReturnable<Boolean> cir) {
		if (connection.getReceiving().isServerbound()) {
			if (protocol == ConnectionProtocol.CONFIGURATION && KLibBridge.s2cConfigPackets.containsKey(id) || protocol == ConnectionProtocol.PLAY && KLibBridge.s2cGamePackets.containsKey(id)) {
				cir.setReturnValue(true);
			}
		} else if (protocol == ConnectionProtocol.CONFIGURATION && KLibBridge.c2sConfigPackets.containsKey(id) || protocol == ConnectionProtocol.PLAY && KLibBridge.c2sGamePackets.containsKey(id)) {
			cir.setReturnValue(true);
		}
	}
}
