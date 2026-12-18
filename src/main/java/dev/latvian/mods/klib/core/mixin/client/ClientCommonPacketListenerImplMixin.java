package dev.latvian.mods.klib.core.mixin.client;

import dev.latvian.mods.klib.net.ClientContext;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.KLibNet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientCommonPacketListenerImpl.class)
public class ClientCommonPacketListenerImplMixin {
	@Shadow
	@Final
	protected Minecraft minecraft;

	@Inject(method = "handleCustomPayload(Lnet/minecraft/network/protocol/common/ClientboundCustomPayloadPacket;)V", at = @At("HEAD"), cancellable = true)
	public void klib$handleCustomPayload(ClientboundCustomPayloadPacket packet, CallbackInfo ci) {
		var type = KLibNet.PAYLOAD_TYPES.get(packet.payload().type().id());

		if (type != null) {
			KLibNet.PACKET_HANDLER.get().accept((CustomPayload) packet.payload(), new ClientContext(minecraft, (ClientCommonPacketListenerImpl) (Object) this));
			ci.cancel();
		}
	}
}
