package dev.latvian.mods.klib.net;

import dev.latvian.mods.klib.util.Side;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;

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
	public void send(CustomPacketPayload payload) {
		listener.send(new ClientboundCustomPayloadPacket(payload));
	}

	@Override
	public ServerPlayer player() {
		if (listener instanceof ServerGamePacketListenerImpl l) {
			return l.player;
		} else {
			throw new IllegalStateException("player() is not available during server configuration stage");
		}
	}

	@Override
	public ServerLevel level() {
		if (listener instanceof ServerGamePacketListenerImpl l) {
			return l.player.level();
		} else {
			throw new IllegalStateException("level() is not available during server configuration stage");
		}
	}

	@Override
	public void disconnect(DisconnectionDetails details) {
		listener.disconnect(details);
	}
}
