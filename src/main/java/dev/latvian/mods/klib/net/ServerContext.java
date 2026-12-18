package dev.latvian.mods.klib.net;

import dev.latvian.mods.klib.util.Side;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import net.minecraft.world.entity.player.Player;

public record ServerContext(MinecraftServer server, ServerCommonPacketListenerImpl listener) implements Context {
	@Override
	public Side side() {
		return Side.SERVER;
	}

	@Override
	public ReentrantBlockableEventLoop<?> eventLoop() {
		return server;
	}

	@Override
	public void send(Packet<?> packet) {
		listener.send(packet);
	}

	@Override
	public Player player() {
		if (listener instanceof ServerGamePacketListenerImpl l) {
			return l.player;
		} else {
			throw new IllegalStateException("player() is not available during server configuration stage");
		}
	}
}
