package dev.latvian.mods.klib.core.mixin.common;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.latvian.mods.klib.core.api.KLibBridge;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientboundCustomPayloadPacket.class)
public abstract class ClientboundCustomPayloadPacketMixin {
	@WrapOperation(method = "lambda$static$2", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/common/custom/DiscardedPayload;codec(Lnet/minecraft/resources/Identifier;I)Lnet/minecraft/network/codec/StreamCodec;"))
	private static <B extends FriendlyByteBuf> StreamCodec<B, ?> klib$configStreamCodec(Identifier id, int maxPayloadSize, Operation<StreamCodec<B, ?>> original) {
		var codec = KLibBridge.s2cConfigPackets.get(id);

		if (codec != null) {
			return (StreamCodec) codec;
		}

		return original.call(id, maxPayloadSize);
	}

	@WrapOperation(method = "lambda$static$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/common/custom/DiscardedPayload;codec(Lnet/minecraft/resources/Identifier;I)Lnet/minecraft/network/codec/StreamCodec;"))
	private static <B extends FriendlyByteBuf> StreamCodec<B, ?> klib$gameStreamCodec(Identifier id, int maxPayloadSize, Operation<StreamCodec<B, ?>> original) {
		var codec = KLibBridge.s2cGamePackets.get(id);

		if (codec != null) {
			return (StreamCodec) codec;
		}

		return original.call(id, maxPayloadSize);
	}
}
