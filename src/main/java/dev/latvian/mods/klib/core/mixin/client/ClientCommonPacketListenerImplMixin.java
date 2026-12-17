package dev.latvian.mods.klib.core.mixin.client;

import dev.latvian.mods.klib.net.KLibClientNet;
import dev.latvian.mods.klib.util.Cast;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientConfigurationPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientCommonPacketListenerImpl.class)
public class ClientCommonPacketListenerImplMixin {
	@Inject(method = "handleCustomPayload(Lnet/minecraft/network/protocol/common/ClientboundCustomPayloadPacket;)V", at = @At("HEAD"), cancellable = true)
	public void klib$handleCustomPayload(ClientboundCustomPayloadPacket packet, CallbackInfo ci) {
		var listener0 = (ClientCommonPacketListenerImpl) (Object) this;

		if (listener0 instanceof ClientConfigurationPacketListenerImpl listener) {
			var handler = KLibClientNet.CONFIG_HANDLERS.get(packet.payload().type());

			if (handler != null) {
				handler.accept(Cast.to(packet.payload()), listener);
				ci.cancel();
			}
		} else if (listener0 instanceof ClientPacketListener listener) {
			var handler = KLibClientNet.GAME_HANDLERS.get(packet.payload().type());

			if (handler != null) {
				handler.accept(Cast.to(packet.payload()), listener);
				ci.cancel();
			}
		}
	}
}
