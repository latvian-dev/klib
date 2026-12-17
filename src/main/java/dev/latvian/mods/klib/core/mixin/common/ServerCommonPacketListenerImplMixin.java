package dev.latvian.mods.klib.core.mixin.common;

import com.mojang.datafixers.util.Pair;
import dev.latvian.mods.klib.core.api.KLibBridge;
import dev.latvian.mods.klib.core.api.KLibObject;
import dev.latvian.mods.klib.util.Cast;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;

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
		var listener0 = (ServerCommonPacketListenerImpl) (Object) this;

		if (listener0 instanceof ServerConfigurationPacketListenerImpl listener) {
			var handler = KLibBridge.c2sConfigPackets.get(packet.payload().type().id());

			if (handler != null) {
				((BiConsumer) ((Pair) handler).getSecond()).accept(Cast.to(packet.payload()), listener);
				ci.cancel();
			}
		} else if (listener0 instanceof ServerGamePacketListenerImpl listener) {
			var handler = KLibBridge.c2sGamePackets.get(packet.payload().type().id());

			if (handler != null) {
				((BiConsumer) ((Pair) handler).getSecond()).accept(Cast.to(packet.payload()), listener);
				ci.cancel();
			}
		}
	}
}
