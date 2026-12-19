package dev.latvian.mods.klib.core.mixin.neoforge;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.latvian.mods.klib.core.api.KLibBridge;
import net.minecraft.network.Connection;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NetworkRegistry.class)
public abstract class NetworkRegistryMixin {
	@Unique
	private static boolean klib$hasChannel(PacketFlow flow, ConnectionProtocol protocol, Identifier id) {
		if (flow == PacketFlow.CLIENTBOUND) {
			return protocol == ConnectionProtocol.CONFIGURATION && KLibBridge.s2cConfigPackets.containsKey(id) || protocol == ConnectionProtocol.PLAY && KLibBridge.s2cGamePackets.containsKey(id);
		} else {
			return protocol == ConnectionProtocol.CONFIGURATION && KLibBridge.c2sConfigPackets.containsKey(id) || protocol == ConnectionProtocol.PLAY && KLibBridge.c2sGamePackets.containsKey(id);
		}
	}

	@Inject(method = "hasChannel(Lnet/minecraft/network/Connection;Lnet/minecraft/network/ConnectionProtocol;Lnet/minecraft/resources/Identifier;)Z", at = @At("HEAD"), cancellable = true)
	private static void klib$hasChannel(Connection connection, ConnectionProtocol protocol, Identifier id, CallbackInfoReturnable<Boolean> cir) {
		if (klib$hasChannel(connection.getDirection().getOpposite(), protocol, id)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "getCodec", at = @At("HEAD"), cancellable = true)
	private static void klib$getCodec(Identifier id, ConnectionProtocol protocol, PacketFlow flow, CallbackInfoReturnable<StreamCodec<? super FriendlyByteBuf, ? extends CustomPacketPayload>> cir) {
		if (klib$hasChannel(flow, protocol, id)) {
			cir.setReturnValue(null);
		}
	}

	@ModifyExpressionValue(method = "lambda$filterGameBundlePackets$0", at = @At(value = "INVOKE", target = "Ljava/util/Map;containsKey(Ljava/lang/Object;)Z"))
	private static boolean klib$filterGameBundlePackets(boolean original, @Local(name = "id") Identifier id) {
		return original || KLibBridge.s2cGamePackets.containsKey(id);
	}
}
