package dev.latvian.mods.klib.core.mixin.common;

import dev.latvian.mods.klib.core.api.KLibBridge;
import dev.latvian.mods.klib.core.api.KLibObject;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class ServerCommonPacketListenerImplMixin implements KLibObject {
	@Shadow
	@Final
	protected MinecraftServer server;

	@Unique
	private Object klib$platformType;

	@Override
	public Object klib$get(int id) {
		return switch (id) {
			case 0 -> server;
			case 1 -> klib$platformType;
			default -> null;
		};
	}

	@Override
	public void klib$set(int id, Object value) {
		if (id == 1) {
			klib$platformType = value;
		}
	}

	@Inject(method = "handleCustomPayload", at = @At("HEAD"), cancellable = true)
	public void klib$handleCustomPayload(ServerboundCustomPayloadPacket packet, CallbackInfo ci) {
		if (KLibBridge.handleServerPacket.test(packet, (ServerCommonPacketListenerImpl) (Object) this)) {
			ci.cancel();
		}
	}
}
