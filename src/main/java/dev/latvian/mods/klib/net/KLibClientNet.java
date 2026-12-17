package dev.latvian.mods.klib.net;

import dev.latvian.mods.klib.KLibBuiltInRegistries;
import dev.latvian.mods.klib.data.DataType;
import dev.latvian.mods.klib.platform.PlatformHelper;
import dev.latvian.mods.klib.registry.CustomRegistry;
import dev.latvian.mods.klib.registry.CustomRegistryMetaInfo;
import dev.latvian.mods.klib.registry.CustomRegistryUpdateCallback;
import dev.latvian.mods.klib.registry.CustomRegistryValueInfo;
import dev.latvian.mods.klib.util.Cast;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientConfigurationPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

public interface KLibClientNet {
	@FunctionalInterface
	interface S2CConfigHandler<Payload extends CustomPacketPayload> extends BiConsumer<Payload, ClientConfigurationPacketListenerImpl> {
		@Override
		void accept(Payload payload, ClientConfigurationPacketListenerImpl listener);

		@FunctionalInterface
		interface Synced<Payload extends CustomPacketPayload> extends S2CConfigHandler<Payload> {
			void acceptSynced(Payload payload, ClientConfigurationPacketListenerImpl listener);

			@Override
			default void accept(Payload payload, ClientConfigurationPacketListenerImpl listener) {
				Minecraft.getInstance().execute(() -> acceptSynced(payload, listener));
			}
		}
	}

	@FunctionalInterface
	interface S2CGameHandler<Payload extends CustomPacketPayload> extends BiConsumer<Payload, ClientPacketListener> {
		@Override
		void accept(Payload payload, ClientPacketListener listener);

		@FunctionalInterface
		interface Synced<Payload extends CustomPacketPayload> extends S2CGameHandler<Payload> {
			void acceptSynced(Payload payload, ClientPacketListener listener);

			@Override
			default void accept(Payload payload, ClientPacketListener listener) {
				Minecraft.getInstance().execute(() -> acceptSynced(payload, listener));
			}
		}
	}

	Map<CustomPacketPayload.Type<?>, BiConsumer<?, ClientConfigurationPacketListenerImpl>> CONFIG_HANDLERS = new Object2ObjectOpenHashMap<>();
	Map<CustomPacketPayload.Type<?>, BiConsumer<?, ClientPacketListener>> GAME_HANDLERS = new Object2ObjectOpenHashMap<>();

	static <Payload extends CustomPacketPayload> void registerHandler(CustomPacketPayload.Type<Payload> type, S2CConfigHandler<Payload> handler) {
		CONFIG_HANDLERS.put(type, handler);
	}

	static <Payload extends CustomPacketPayload> void registerHandler(CustomPacketPayload.Type<Payload> type, S2CGameHandler<Payload> handler) {
		GAME_HANDLERS.put(type, handler);
	}

	static <Payload extends CustomPacketPayload> void registerSyncedHandler(CustomPacketPayload.Type<Payload> type, S2CConfigHandler.Synced<Payload> handler) {
		registerHandler(type, handler);
	}

	static <Payload extends CustomPacketPayload> void registerSyncedHandler(CustomPacketPayload.Type<Payload> type, S2CGameHandler.Synced<Payload> handler) {
		registerHandler(type, handler);
	}

	static void init() {
		registerSyncedHandler(SyncKLibConfigDataPayload.TYPE, KLibClientNet::handleConfigDataSync);
		registerSyncedHandler(SyncKLibGameDataPayload.TYPE, KLibClientNet::handleGameDataSync);
	}

	private static void handleConfigDataSync(SyncKLibConfigDataPayload payload, ClientConfigurationPacketListenerImpl listener) {
		boolean sharedScope = listener.getConnection().isMemoryConnection();

		var registryAccess = listener.receivedRegistries;
		var map = payload.registries().stream().collect(Collectors.toMap(CustomRegistryMetaInfo::registryId, Function.identity()));

		var dataTypes = new ReferenceOpenHashSet<>(DataType.getAll().stream().map(DataType::key).toList());
		var missingTypes = new ArrayList<String>();

		for (var dataType : payload.dataTypes()) {
			if (!dataTypes.contains(dataType)) {
				missingTypes.add(dataType);
			}
		}

		if (!missingTypes.isEmpty()) {
			listener.getConnection().disconnect(Component.literal("Server has KLib DataTypes that client does not:\n\n" + String.join("\n", missingTypes)));
			return;
		}

		var missingRegistries = new ArrayList<String>();

		for (var registry : payload.registries()) {
			if (!CustomRegistry.ALL.containsKey(registry.registryId())) {
				missingRegistries.add(registry.registryId());
			}
		}

		if (!missingRegistries.isEmpty()) {
			listener.getConnection().disconnect(Component.literal("Server has KLib CustomRegistries that client does not:\n\n" + String.join("\n", missingRegistries)));
			return;
		}

		for (var registry : CustomRegistry.ALL.values()) {
			var info = map.get(registry.registryId());
			registry.readMeta(Cast.to(info));
			registry.readValues(List.of(), registryAccess, payload.platformType(), CustomRegistryUpdateCallback.Type.REMOTE_CONFIG, sharedScope);
		}

		KLibBuiltInRegistries.CLIENT_REGISTRY_ACCESS = registryAccess;

		listener.send(new SyncKLibConfigDataResponsePayload(PlatformHelper.INSTANCE.getPlatform()));
	}

	private static void handleGameDataSync(SyncKLibGameDataPayload payload, ClientPacketListener listener) {
		boolean sharedScope = listener.getConnection().isMemoryConnection();
		var registryAccess = listener.registryAccess();
		var map = payload.values().stream().collect(Collectors.toMap(CustomRegistryValueInfo::registryId, Function.identity()));

		for (var registry : CustomRegistry.ALL.values()) {
			var info = map.get(registry.registryId());
			registry.readValues(info == null ? List.of() : info.valueInfos(), registryAccess, payload.platformType(), CustomRegistryUpdateCallback.Type.REMOTE_PLAY, sharedScope);
		}
	}
}
