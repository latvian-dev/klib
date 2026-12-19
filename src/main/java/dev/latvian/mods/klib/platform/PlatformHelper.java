package dev.latvian.mods.klib.platform;

import dev.latvian.mods.klib.KLib;
import dev.latvian.mods.klib.KLibBuiltInRegistries;
import dev.latvian.mods.klib.block.BlockStatePalette;
import dev.latvian.mods.klib.block.collection.BlockCollection;
import dev.latvian.mods.klib.block.filter.BlockFilter;
import dev.latvian.mods.klib.bulk.BulkLevelModification;
import dev.latvian.mods.klib.data.DataTypeCommandInfoRegistry;
import dev.latvian.mods.klib.data.DataTypeRegistry;
import dev.latvian.mods.klib.data.DataTypes;
import dev.latvian.mods.klib.data.JOMLDataTypes;
import dev.latvian.mods.klib.entity.filter.EntityFilter;
import dev.latvian.mods.klib.entity.number.EntityNumber;
import dev.latvian.mods.klib.gradient.Gradient;
import dev.latvian.mods.klib.icon.Icon;
import dev.latvian.mods.klib.interpolation.Interpolation;
import dev.latvian.mods.klib.knumber.KNumber;
import dev.latvian.mods.klib.kvector.KVector;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.SyncKLibConfigDataPayload;
import dev.latvian.mods.klib.net.SyncKLibGameDataPayload;
import dev.latvian.mods.klib.net.VanillaKLibByteBuf;
import dev.latvian.mods.klib.registry.CustomRegistry;
import dev.latvian.mods.klib.registry.CustomRegistryCollector;
import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;
import dev.latvian.mods.klib.shape.Shape;
import dev.latvian.mods.klib.util.Cast;
import dev.latvian.mods.klib.util.GameUtils;
import dev.latvian.mods.klib.util.Side;
import dev.latvian.mods.klib.visual.Visual;
import dev.latvian.mods.klib.volume.Volume;
import io.netty.buffer.ByteBuf;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.lang.annotation.Annotation;
import java.lang.annotation.ElementType;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;

public class PlatformHelper {
	public static PlatformHelper INSTANCE = new PlatformHelper();

	public PlatformType getPlatform() {
		return PlatformType.OTHER;
	}

	public Side getGameType() {
		return Side.SERVER;
	}

	public Side getCurrentThreadType() {
		return Side.SERVER;
	}

	public boolean isDevEnv() {
		return false;
	}

	public Path getGameDirectory() {
		return Path.of("");
	}

	public Path getConfigDirectory() {
		return getGameDirectory().resolve("config");
	}

	public Path getModsDirectory() {
		return getGameDirectory().resolve("mods");
	}

	public Path getLocalDirectory() {
		return getGameDirectory().resolve("local");
	}

	public PlatformType getPlatformOf(ByteBuf buf) {
		return PlatformType.OTHER;
	}

	public RegistryFriendlyByteBuf createBuffer(ByteBuf source, RegistryAccess access, PlatformType platformType) {
		return new RegistryFriendlyByteBuf(source, access);
	}

	public RegistryFriendlyByteBuf createBuffer(ByteBuf source, RegistryAccess access) {
		return createBuffer(source, access, getPlatform());
	}

	public RegistryFriendlyByteBuf createBuffer(ByteBuf source, ByteBuf parent) {
		if (parent instanceof RegistryFriendlyByteBuf r) {
			return createBuffer(source, r.registryAccess(), getPlatformOf(parent));
		} else {
			return createBuffer(source, KLibBuiltInRegistries.getRegistryAccess(), getPlatformOf(parent));
		}
	}

	public Function<ByteBuf, RegistryFriendlyByteBuf> createDecorator(RegistryAccess access) {
		return RegistryFriendlyByteBuf.decorator(access);
	}

	public RegistryFriendlyByteBuf createKLibBuffer(ByteBuf source, RegistryAccess access, PlatformType platformType) {
		return new VanillaKLibByteBuf(source, access);
	}

	public RegistryFriendlyByteBuf createKLibBuffer(ByteBuf source) {
		if (source instanceof RegistryFriendlyByteBuf r) {
			return new VanillaKLibByteBuf(source, r.registryAccess());
		} else {
			return new VanillaKLibByteBuf(source, KLibBuiltInRegistries.getRegistryAccess());
		}
	}

	public void load(Class<? extends Annotation> annotation, Set<ElementType> elementTypes, ScannedAnnotationCallback callback) {
	}

	@Nullable
	public Path findFile(String... path) {
		throw new UnsupportedOperationException("Not supported on bukkit");
	}

	@Nullable
	public Path findFile(PackType type, Identifier id) {
		var path = id.getPath().split("/");
		var pathParts = new String[path.length + 2];
		pathParts[0] = type.getDirectory();
		pathParts[1] = id.getNamespace();
		System.arraycopy(path, 0, pathParts, 2, path.length);
		return findFile(pathParts);
	}

	public List<PlatformModInfo> getModList() {
		return List.of();
	}

	public boolean isModLoaded(String modId) {
		return false;
	}

	public Level getLevel(CommandSourceStack source) {
		return source.getLevel();
	}

	public AABB infiniteAABB() {
		return new AABB(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY);
	}

	public Player getClientPlayer() {
		throw new IllegalArgumentException("Can't get client player from server side");
	}

	public Level getClientLevel() {
		throw new IllegalArgumentException("Can't get client level from server side");
	}

	public Iterable<Entity> getEntities(Level level) {
		if (level instanceof ServerLevel serverLevel) {
			return serverLevel.getEntities().getAll();
		} else {
			return List.of();
		}
	}

	public boolean isLocalServer(Level level) {
		return level.getServer().isSingleplayer();
	}

	public Stream<LevelChunk> getLevelChunks(Level level) {
		if (level instanceof ServerLevel serverLevel) {
			return GameUtils.getVisibleChunkMap(serverLevel.getChunkSource().chunkMap).values().stream().map(ChunkHolder::getTickingChunk).filter(c -> c != null && !c.isEmpty());
		} else {
			return Stream.empty();
		}
	}

	@Nullable
	public String getServerBrand(ReentrantBlockableEventLoop<?> environment) {
		return null;
	}

	public CommandSourceStack createGenericCommandSourceStack(Level level) {
		return new CommandSourceStack(
			CommandSource.NULL,
			Vec3.atLowerCornerOf(level.getRespawnData().pos()),
			Vec2.ZERO,
			(ServerLevel) level,
			LevelBasedPermissionSet.OWNER,
			Component.literal("Server"),
			level.getServer()
		);
	}

	public void collectDataTypes(DataTypeRegistry registry) {
		for (var reg : CustomRegistry.ALL.values()) {
			registry.register(reg.dataType());
		}

		DataTypes.register(registry);
		JOMLDataTypes.register(registry);
	}

	public void collectCustomRegistries(CustomRegistryCollector registry) {
		KLib.builtInRegistries(registry);
	}

	private static <T> void register(DataTypeCommandInfoRegistry registry, CustomRegistry<T> customRegistry) {
		registry.register(customRegistry.dataType(), customRegistry::createArgument, null);
	}

	public void collectDataTypeCommandInfos(DataTypeCommandInfoRegistry registry) {
		for (var customRegistry : CustomRegistry.ALL.values()) {
			register(registry, Cast.to(customRegistry));
		}

		DataTypes.registerCommandInfos(registry);
	}

	public void collectInterpolationTypes(CustomRegistryTypeCollector<Interpolation> registry) {
		Interpolation.builtInTypes(registry);
	}

	public void collectShapeTypes(CustomRegistryTypeCollector<Shape> registry) {
		Shape.builtInTypes(registry);
	}

	public void collectGradientTypes(CustomRegistryTypeCollector<Gradient> registry) {
		Gradient.builtInTypes(registry);
	}

	public void collectBlockStatePaletteTypes(CustomRegistryTypeCollector<BlockStatePalette> registry) {
		BlockStatePalette.builtInTypes(registry);
	}

	public void collectBlockCollectionTypes(CustomRegistryTypeCollector<BlockCollection> registry) {
		BlockCollection.builtInTypes(registry);
	}

	public void collectBlockFilterTypes(CustomRegistryTypeCollector<BlockFilter> registry) {
		BlockFilter.builtInTypes(registry);
	}

	public void collectEntityFilterTypes(CustomRegistryTypeCollector<EntityFilter> registry) {
		EntityFilter.builtInTypes(registry);
	}

	public void collectEntityNumberTypes(CustomRegistryTypeCollector<EntityNumber> registry) {
		EntityNumber.builtInTypes(registry);
	}

	public void collectKNumberTypes(CustomRegistryTypeCollector<KNumber> registry) {
		KNumber.builtInTypes(registry);
	}

	public void collectKVectorTypes(CustomRegistryTypeCollector<KVector> registry) {
		KVector.builtInTypes(registry);
	}

	public void collectIconTypes(CustomRegistryTypeCollector<Icon> registry) {
		Icon.builtInTypes(registry);
	}

	public void collectBulkLevelModificationTypes(CustomRegistryTypeCollector<BulkLevelModification> registry) {
		BulkLevelModification.builtInTypes(registry);
	}

	public void collectVisualTypes(CustomRegistryTypeCollector<Visual> registry) {
		Visual.builtInTypes(registry);
	}

	public void collectVolumeTypes(CustomRegistryTypeCollector<Volume> registry) {
		Volume.builtInTypes(registry);
	}

	public void handleSync(ReentrantBlockableEventLoop<?> eventLoop, Runnable task) {
		eventLoop.execute(task);
	}

	public void handleConfigSync(SyncKLibConfigDataPayload payload, Context ctx) {
	}

	public void handleGameSync(SyncKLibGameDataPayload payload, Context ctx) {
	}
}
