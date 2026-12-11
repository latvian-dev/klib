package dev.latvian.mods.klib.core.mixin.bukkit;

import dev.latvian.mods.klib.core.api.bukkit.KLibClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ClientboundCustomPayloadPacket.class)
public abstract class ClientboundCustomPayloadPacketMixin {
	@ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, name = "payload")
	private static CustomPacketPayload klib$wrap(CustomPacketPayload payload) {
		return KLibClientboundCustomPayloadPacket.wrap(payload);
	}
}
