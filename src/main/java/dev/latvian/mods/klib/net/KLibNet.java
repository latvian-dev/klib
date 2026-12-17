package dev.latvian.mods.klib.net;

import com.mojang.datafixers.util.Pair;
import dev.latvian.mods.klib.util.GameUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

public interface KLibNet {
	@FunctionalInterface
	interface C2SConfigHandler<Payload extends CustomPacketPayload> extends BiConsumer<Payload, ServerConfigurationPacketListenerImpl> {
		@Override
		void accept(Payload payload, ServerConfigurationPacketListenerImpl listener);

		@FunctionalInterface
		interface Synced<Payload extends CustomPacketPayload> extends C2SConfigHandler<Payload> {
			void acceptSynced(Payload payload, ServerConfigurationPacketListenerImpl listener);

			@Override
			default void accept(Payload payload, ServerConfigurationPacketListenerImpl listener) {
				GameUtils.getServer(listener).execute(() -> acceptSynced(payload, listener));
			}
		}
	}

	@FunctionalInterface
	interface C2SGameHandler<Payload extends CustomPacketPayload> extends BiConsumer<Payload, ServerGamePacketListenerImpl> {
		@Override
		void accept(Payload payload, ServerGamePacketListenerImpl listener);

		@FunctionalInterface
		interface Synced<Payload extends CustomPacketPayload> extends C2SGameHandler<Payload> {
			void acceptSynced(Payload payload, ServerGamePacketListenerImpl listener);

			@Override
			default void accept(Payload payload, ServerGamePacketListenerImpl listener) {
				GameUtils.getServer(listener).execute(() -> acceptSynced(payload, listener));
			}
		}
	}

	List<Function<ServerConfigurationPacketListenerImpl, ConfigurationTask>> CONFIG_TASKS = new ArrayList<>();
	Map<Identifier, Pair<StreamCodec<? super FriendlyByteBuf, ?>, BiConsumer<?, ServerConfigurationPacketListenerImpl>>> C2S_CONFIG_PACKETS = new Object2ObjectOpenHashMap<>();
	Map<Identifier, Pair<StreamCodec<? super RegistryFriendlyByteBuf, ?>, BiConsumer<?, ServerGamePacketListenerImpl>>> C2S_GAME_PACKETS = new Object2ObjectOpenHashMap<>();
	Map<Identifier, StreamCodec<? super FriendlyByteBuf, ?>> S2C_CONFIG_PACKETS = new Object2ObjectOpenHashMap<>();
	Map<Identifier, StreamCodec<? super RegistryFriendlyByteBuf, ?>> S2C_GAME_PACKETS = new Object2ObjectOpenHashMap<>();

	static void registerTask(Function<ServerConfigurationPacketListenerImpl, ConfigurationTask> task) {
		CONFIG_TASKS.add(task);
	}

	static <Payload extends CustomPacketPayload> void registerPacket(CustomPacketPayload.Type<Payload> type, StreamCodec<? super FriendlyByteBuf, Payload> streamCodec, C2SConfigHandler<Payload> handler) {
		C2S_CONFIG_PACKETS.put(type.id(), Pair.of(streamCodec, handler));
	}

	static <Payload extends CustomPacketPayload> void registerPacket(CustomPacketPayload.Type<Payload> type, StreamCodec<? super RegistryFriendlyByteBuf, Payload> streamCodec, C2SGameHandler<Payload> handler) {
		C2S_GAME_PACKETS.put(type.id(), Pair.of(streamCodec, handler));
	}

	static <Payload extends CustomPacketPayload> void registerSyncedPacket(CustomPacketPayload.Type<Payload> type, StreamCodec<? super FriendlyByteBuf, Payload> streamCodec, C2SConfigHandler.Synced<Payload> handler) {
		registerPacket(type, streamCodec, handler);
	}

	static <Payload extends CustomPacketPayload> void registerSyncedPacket(CustomPacketPayload.Type<Payload> type, StreamCodec<? super RegistryFriendlyByteBuf, Payload> streamCodec, C2SGameHandler.Synced<Payload> handler) {
		registerPacket(type, streamCodec, handler);
	}

	/**
	 * Requires {@link KLibClientNet#registerHandler(CustomPacketPayload.Type, KLibClientNet.S2CConfigHandler)} on client side
	 */
	static <Payload extends CustomPacketPayload> void registerClientConfigPacket(CustomPacketPayload.Type<Payload> type, StreamCodec<? super FriendlyByteBuf, Payload> streamCodec) {
		S2C_CONFIG_PACKETS.put(type.id(), streamCodec);
	}

	/**
	 * Requires {@link KLibClientNet#registerHandler(CustomPacketPayload.Type, KLibClientNet.S2CGameHandler)} on client side
	 */
	static <Payload extends CustomPacketPayload> void registerClientPacket(CustomPacketPayload.Type<Payload> type, StreamCodec<? super RegistryFriendlyByteBuf, Payload> streamCodec) {
		S2C_GAME_PACKETS.put(type.id(), streamCodec);
	}

	static void init() {
		registerTask(SyncKLibDataTask::new);
		registerSyncedPacket(SyncKLibConfigDataResponsePayload.TYPE, SyncKLibConfigDataResponsePayload.STREAM_CODEC, SyncKLibConfigDataResponsePayload::handle);
		registerClientConfigPacket(SyncKLibConfigDataPayload.TYPE, SyncKLibConfigDataPayload.STREAM_CODEC);
		registerClientPacket(SyncKLibGameDataPayload.TYPE, SyncKLibGameDataPayload.STREAM_CODEC);
	}
}
