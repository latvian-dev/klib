package dev.latvian.mods.klib.net;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class S2CPacketBundleBuilder implements S2CPacketConsumer {
	private static final int MAX_PER_BUNDLE = 4095;

	private List<Packet<? super ClientGamePacketListener>> list;

	@Override
	public void s2c(@Nullable Packet<? super ClientGamePacketListener> packet) {
		if (packet == null) {
			return;
		}

		if (list == null) {
			list = new ArrayList<>(1);
		}

		list.add(packet);
	}

	public void reset() {
		list = null;
	}

	public void send(S2CPacketConsumer other) {
		var list1 = list;

		if (list1 == null) {
			return;
		}

		while (!list1.isEmpty()) {
			if (list1.size() == 1) {
				other.s2c(list1.getFirst());
				return;
			} else if (list1.size() <= MAX_PER_BUNDLE) {
				other.s2c(new ClientboundBundlePacket(list1));
				return;
			} else {
				var packet = new ClientboundBundlePacket(list1.subList(0, MAX_PER_BUNDLE));
				other.s2c(packet);
				list1 = list1.subList(MAX_PER_BUNDLE, list1.size());
			}
		}
	}

	public List<Packet<? super ClientGamePacketListener>> build() {
		var list1 = list;

		if (list1 == null || list1.isEmpty()) {
			return List.of();
		}

		List<Packet<? super ClientGamePacketListener>> result = new ArrayList<>(1);

		while (!list1.isEmpty()) {
			if (list1.size() == 1) {
				result.add(list1.getFirst());
				break;
			} else if (list1.size() <= MAX_PER_BUNDLE) {
				result.add(new ClientboundBundlePacket(list1));
				break;
			} else {
				var packet = new ClientboundBundlePacket(list1.subList(0, MAX_PER_BUNDLE));
				result.add(packet);
				list1 = list1.subList(MAX_PER_BUNDLE, list1.size());
			}
		}

		return result;
	}

	public void sendUnbundled(S2CPacketConsumer other) {
		if (list == null || list.isEmpty()) {
			return;
		}

		for (var packet : list) {
			sendUnbundled0(other, packet);
		}
	}

	private void sendUnbundled0(S2CPacketConsumer other, Packet<? super ClientGamePacketListener> packet) {
		if (packet instanceof ClientboundBundlePacket bundle) {
			for (var packet1 : bundle.subPackets()) {
				sendUnbundled0(other, packet1);
			}
		} else {
			other.s2c(packet);
		}
	}

	public List<Packet<? super ClientGamePacketListener>> buildUnbundled() {
		List<Packet<? super ClientGamePacketListener>> result = new ArrayList<>(1);
		sendUnbundled(result::add);
		return result;
	}

	public void send(ServerPlayer player) {
		for (var packet : build()) {
			player.connection.send(packet);
		}
	}

	public void send(ServerLevel level) {
		for (var packet : build()) {
			for (var player : level.players()) {
				player.connection.send(packet);
			}
		}
	}

	public void send(MinecraftServer server) {
		for (var packet : build()) {
			for (var player : server.getPlayerList().getPlayers()) {
				player.connection.send(packet);
			}
		}
	}
}
