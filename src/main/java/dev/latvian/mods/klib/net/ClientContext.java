package dev.latvian.mods.klib.net;

import dev.latvian.mods.klib.util.Side;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import net.minecraft.world.entity.player.Player;

public record ClientContext(Minecraft mc, ClientCommonPacketListenerImpl listener) implements Context {
	@Override
	public Side side() {
		return Side.CLIENT;
	}

	@Override
	public ReentrantBlockableEventLoop<?> eventLoop() {
		return mc;
	}

	@Override
	public void send(Packet<?> packet) {
		listener.send(packet);
	}

	@Override
	public Player player() {
		if (listener instanceof ClientPacketListener) {
			return mc.player;
		} else {
			throw new IllegalStateException("player() is not available during client configuration stage");
		}
	}
}
