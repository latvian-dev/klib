package dev.latvian.mods.klib.platform;

import dev.latvian.mods.klib.KLibBuiltInRegistries;
import dev.latvian.mods.klib.data.DataType;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.SyncKLibConfigDataPayload;
import dev.latvian.mods.klib.net.SyncKLibConfigDataResponsePayload;
import dev.latvian.mods.klib.net.SyncKLibGameDataPayload;
import dev.latvian.mods.klib.registry.CustomRegistry;
import dev.latvian.mods.klib.registry.CustomRegistryMetaInfo;
import dev.latvian.mods.klib.registry.CustomRegistryUpdateCallback;
import dev.latvian.mods.klib.registry.CustomRegistryValueInfo;
import dev.latvian.mods.klib.util.Cast;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientConfigurationPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.ClientCommandSourceStack;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class NeoClientPlatformHelper extends NeoPlatformHelper {
	public NeoClientPlatformHelper(ModContainer mod) {
		super(mod);
	}

	@Override
	public Player getClientPlayer() {
		return Minecraft.getInstance().player;
	}

	@Override
	public Level getClientLevel() {
		return Minecraft.getInstance().level;
	}

	@Override
	public Iterable<Entity> getEntities(Level level) {
		if (level instanceof ClientLevel clientLevel) {
			return clientLevel.entitiesForRendering();
		} else {
			return super.getEntities(level);
		}
	}

	@Override
	public boolean isLocalServer(Level level) {
		if (level instanceof ClientLevel) {
			var mc = Minecraft.getInstance();
			return mc.isLocalServer();
		} else {
			return super.isLocalServer(level);
		}
	}

	@Override
	public Stream<LevelChunk> getLevelChunks(Level level) {
		if (level instanceof ClientLevel clientLevel) {
			var chunks = clientLevel.getChunkSource().storage.chunks;
			int len = chunks.length();
			var list = new ArrayList<LevelChunk>(len);

			for (int i = 0; i < len; i++) {
				var chunk = chunks.get(i);

				if (chunk != null && !chunk.isEmpty()) {
					list.add(chunk);
				}
			}

			return list.stream();
		} else {
			return super.getLevelChunks(level);
		}
	}

	@Override
	@Nullable
	public String getServerBrand(ReentrantBlockableEventLoop<?> environment) {
		if (environment instanceof Minecraft mc) {
			var p = mc.player;
			return p == null ? null : p.connection.serverBrand();
		} else {
			return super.getServerBrand(environment);
		}
	}

	@Override
	public CommandSourceStack createGenericCommandSourceStack(Level level) {
		if (level.isClientSide()) {
			return new ClientCommandSourceStack(
				CommandSource.NULL,
				Vec3.atLowerCornerOf(level.getRespawnData().pos()),
				Vec2.ZERO,
				LevelBasedPermissionSet.OWNER,
				null
			);
		} else {
			return super.createGenericCommandSourceStack(level);
		}
	}

	@Override
	public void handleConfigSync(SyncKLibConfigDataPayload payload, Context ctx) {
		var listener = (ClientConfigurationPacketListenerImpl) ctx.listener();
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

		listener.send(new SyncKLibConfigDataResponsePayload(
			PlatformHelper.INSTANCE.getPlatform()
		));
	}

	@Override
	public void handleGameSync(SyncKLibGameDataPayload payload, Context ctx) {
		var listener = (ClientPacketListener) ctx.listener();
		boolean sharedScope = listener.getConnection().isMemoryConnection();
		var registryAccess = listener.registryAccess();
		var map = payload.values().stream().collect(Collectors.toMap(CustomRegistryValueInfo::registryId, Function.identity()));

		for (var registry : CustomRegistry.ALL.values()) {
			var info = map.get(registry.registryId());
			registry.readValues(info == null ? List.of() : info.valueInfos(), registryAccess, payload.platformType(), CustomRegistryUpdateCallback.Type.REMOTE_PLAY, sharedScope);
		}
	}
}
