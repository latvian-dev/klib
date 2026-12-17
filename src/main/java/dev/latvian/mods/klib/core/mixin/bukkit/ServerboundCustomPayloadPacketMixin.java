package dev.latvian.mods.klib.core.mixin.bukkit;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.datafixers.util.Pair;
import dev.latvian.mods.klib.core.api.KLibBridge;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerboundCustomPayloadPacket.class)
public class ServerboundCustomPayloadPacketMixin {
	@WrapOperation(method = "lambda$static$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/common/custom/DiscardedPayload;codec(Lnet/minecraft/resources/Identifier;I)Lnet/minecraft/network/codec/StreamCodec;"))
	private static <B extends FriendlyByteBuf> StreamCodec<B, ?> klib$gameStreamCodec(Identifier id, int maxPayloadSize, Operation<StreamCodec<B, ?>> original) {
		var configCodec = KLibBridge.c2sConfigPackets.get(id);

		if (configCodec != null) {
			return (StreamCodec) ((Pair) configCodec).getFirst();
		}

		var gameCodec = KLibBridge.c2sGamePackets.get(id);

		if (gameCodec != null) {
			return (StreamCodec) ((Pair) gameCodec).getFirst();
		}

		return original.call(id, maxPayloadSize);
	}
}
