package dev.latvian.mods.klib.net;

import dev.latvian.mods.klib.util.Side;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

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
	public void send(CustomPacketPayload payload) {
		listener.send(payload);
	}

	@Override
	public Player player() {
		if (listener instanceof ClientPacketListener) {
			return mc.player;
		} else {
			throw new IllegalStateException("player() is not available during client configuration stage");
		}
	}

	@Override
	public Level level() {
		if (listener instanceof ClientPacketListener) {
			return mc.level;
		} else {
			throw new IllegalStateException("level() is not available during client configuration stage");
		}
	}

	@Override
	public void disconnect(DisconnectionDetails details) {
		listener.getConnection().disconnect(details);
	}
}
