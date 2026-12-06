package dev.latvian.mods.klib.util;

import dev.latvian.mods.klib.core.KLibExtensions;
import dev.latvian.mods.klib.core.api.KLibBridge;
import dev.latvian.mods.klib.platform.PlatformHelper;
import dev.latvian.mods.klib.platform.PlatformType;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

public interface GameUtils {
	static MinecraftServer getServer(ServerCommonPacketListenerImpl packetListener) {
		return KLibExtensions.get(packetListener, 0);
	}

	static Stream<LevelChunk> getChunks(Level level) {
		return PlatformHelper.INSTANCE.getLevelChunks(level);
	}

	static Stream<BlockEntity> getAllBlockEntities(Level level) {
		return getChunks(level).flatMap(c -> c.getBlockEntities().values().stream());
	}

	static Long2ObjectLinkedOpenHashMap<ChunkHolder> getVisibleChunkMap(ChunkMap chunkMap) {
		return KLibExtensions.get(chunkMap, 0);
	}

	static CommandSourceStack with(CommandSourceStack commandSourceStack, String key, Object value) {
		Map<String, Object> map0 = KLibExtensions.get(commandSourceStack, 0);
		CommandSourceStack copy = KLibExtensions.get(commandSourceStack, 1);

		if (map0 == null || map0.isEmpty()) {
			KLibExtensions.set(copy, 0, Map.of(key, value));
		} else {
			var map = new HashMap<>(map0.size());
			map.putAll(map0);
			map.put(key, value);
			KLibExtensions.set(copy, 0, map);
		}

		return copy;
	}

	@Nullable
	static <T> T get(CommandSourceStack commandSourceStack, String key) {
		Map<String, Object> map = KLibExtensions.get(commandSourceStack, 0);
		return map == null || map.isEmpty() ? null : Cast.to(map.get(key));
	}

	@Nullable
	static PlatformType getClientPlatform(ServerPlayer player) {
		return KLibExtensions.get(player.connection, 1);
	}

	static void setWeatherParameters(MinecraftServer server, int clearTime, int rainTime, boolean raining, boolean thundering) {
		KLibBridge.setWeatherParameters.apply(server, clearTime, rainTime, raining, thundering);
	}

	static <T> void setGameRule(GameRules gameRules, GameRule<T> rule, T value, MinecraftServer server) {
		KLibBridge.setGameRule.apply(gameRules, rule, value, server);
	}
}
