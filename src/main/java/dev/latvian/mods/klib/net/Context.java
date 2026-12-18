package dev.latvian.mods.klib.net;

import dev.latvian.mods.klib.util.GameUtils;
import dev.latvian.mods.klib.util.Side;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public interface Context {
	Side side();

	default boolean isConfig() {
		return listener().protocol() == ConnectionProtocol.CONFIGURATION;
	}

	default MinecraftServer server() {
		if (listener() instanceof ServerCommonPacketListenerImpl listener) {
			return GameUtils.getServer(listener);
		} else {
			throw new IllegalStateException("server() not available in S2C packets");
		}
	}

	ReentrantBlockableEventLoop<?> eventLoop();

	PacketListener listener();

	void send(Packet<?> packet);

	Player player();

	default Level level() {
		return player().level();
	}

	default void sync(Runnable task) {
		eventLoop().execute(task);
	}

	default CompletableFuture<Void> syncFuture(Runnable task) {
		return eventLoop().submit(task);
	}

	default <T> CompletableFuture<T> syncFuture(Supplier<T> task) {
		return eventLoop().submit(task);
	}

	default boolean isAdmin() {
		return level().getServer().isSingleplayer() || player().permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
	}

	default void finishTask(ConfigurationTask.Type type) {
		if (listener() instanceof ServerConfigurationPacketListenerImpl listener) {
			listener.finishCurrentTask(type);
		} else {
			throw new UnsupportedOperationException("Attempted to complete a configuration task outside of the server configuration phase!");
		}
	}
}
