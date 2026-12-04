package dev.latvian.mods.klib.core.mixin.common;

import dev.latvian.mods.klib.core.api.KLibObject;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class ServerCommonPacketListenerImplMixin implements KLibObject {
	@Shadow
	@Final
	protected MinecraftServer server;

	@Unique
	private Object vl$platformType;

	@Override
	public Object klib$get(int id) {
		return switch (id) {
			case 0 -> server;
			case 1 -> vl$platformType;
			default -> null;
		};
	}

	@Override
	public void klib$set(int id, Object value) {
		if (id == 1) {
			vl$platformType = value;
		}
	}
}
