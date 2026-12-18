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
		if (list == null || list.isEmpty()) {
			return List.of();
		} else if (list.size() == 1) {
			return List.of(list.getFirst());
		} else {
			var result = new ArrayList<Packet<? super ClientGamePacketListener>>(1);
			send(result::add);
			return result;
		}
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
		if (list == null || list.isEmpty()) {
			return List.of();
		} else if (list.size() == 1 && !(list.getFirst() instanceof ClientboundBundlePacket)) {
			return List.of(list.getFirst());
		} else {
			var result = new ArrayList<Packet<? super ClientGamePacketListener>>(1);

			for (var packet : list) {
				sendUnbundled0(result::add, packet);
			}

			return result;
		}
	}

	public void send(ServerPlayer player) {
		var packets = build();

		if (!packets.isEmpty()) {
			for (var packet : packets) {
				player.connection.send(packet);
			}
		}
	}

	public void send(ServerLevel level) {
		var packets = build();

		if (!packets.isEmpty()) {
			var players = level.players();

			for (var packet : packets) {
				for (var player : players) {
					player.connection.send(packet);
				}
			}
		}
	}

	public void send(MinecraftServer server) {
		var packets = build();

		if (!packets.isEmpty()) {
			var players = server.getPlayerList().getPlayers();

			for (var packet : packets) {
				for (var player : players) {
					player.connection.send(packet);
				}
			}
		}
	}
}
