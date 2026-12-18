package dev.latvian.mods.klib.platform;

import dev.latvian.mods.klib.KLibBuiltInRegistries;
import dev.latvian.mods.klib.block.BlockStatePalette;
import dev.latvian.mods.klib.block.BlockStatePaletteTypeRegistryEvent;
import dev.latvian.mods.klib.block.collection.BlockCollection;
import dev.latvian.mods.klib.block.collection.BlockCollectionTypeRegistryEvent;
import dev.latvian.mods.klib.block.filter.BlockFilter;
import dev.latvian.mods.klib.block.filter.BlockFilterTypeRegistryEvent;
import dev.latvian.mods.klib.bulk.BulkLevelModification;
import dev.latvian.mods.klib.bulk.BulkLevelModificationRegistryEvent;
import dev.latvian.mods.klib.command.CustomRegistryRegistryEvent;
import dev.latvian.mods.klib.data.DataTypeCommandInfoRegistry;
import dev.latvian.mods.klib.data.DataTypeCommandInfoRegistryEvent;
import dev.latvian.mods.klib.data.DataTypeRegistry;
import dev.latvian.mods.klib.data.DataTypeRegistryEvent;
import dev.latvian.mods.klib.entity.filter.EntityFilter;
import dev.latvian.mods.klib.entity.filter.EntityFilterTypeRegistryEvent;
import dev.latvian.mods.klib.entity.number.EntityNumber;
import dev.latvian.mods.klib.entity.number.EntityNumberTypeRegistryEvent;
import dev.latvian.mods.klib.gradient.Gradient;
import dev.latvian.mods.klib.gradient.GradientTypeRegistryEvent;
import dev.latvian.mods.klib.icon.Icon;
import dev.latvian.mods.klib.icon.IconTypeRegistryEvent;
import dev.latvian.mods.klib.interpolation.Interpolation;
import dev.latvian.mods.klib.interpolation.InterpolationTypeRegistryEvent;
import dev.latvian.mods.klib.knumber.KNumber;
import dev.latvian.mods.klib.knumber.KNumberTypeRegistryEvent;
import dev.latvian.mods.klib.kvector.KVector;
import dev.latvian.mods.klib.kvector.KVectorTypeRegistryEvent;
import dev.latvian.mods.klib.net.NeoKLibByteBuf;
import dev.latvian.mods.klib.registry.CustomRegistryCollector;
import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;
import dev.latvian.mods.klib.shape.Shape;
import dev.latvian.mods.klib.shape.ShapeTypeRegistryEvent;
import dev.latvian.mods.klib.util.Side;
import dev.latvian.mods.klib.visual.Visual;
import dev.latvian.mods.klib.visual.VisualTypeRegistryEvent;
import dev.latvian.mods.klib.volume.Volume;
import dev.latvian.mods.klib.volume.VolumeRegistryEvent;
import io.netty.buffer.ByteBuf;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.ModLoader;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.modscan.ModAnnotation;
import net.neoforged.fml.util.thread.EffectiveSide;
import net.neoforged.neoforge.network.connection.ConnectionType;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Type;

import java.lang.annotation.Annotation;
import java.lang.annotation.ElementType;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

public class NeoPlatformHelper extends PlatformHelper {
	public final ModContainer mod;

	public NeoPlatformHelper(ModContainer mod) {
		this.mod = mod;
	}

	@Override
	public PlatformType getPlatform() {
		return PlatformType.NEOFORGE;
	}

	@Override
	public Side getGameType() {
		return FMLLoader.getCurrent().getDist().isClient() ? Side.CLIENT : Side.SERVER;
	}

	@Override
	public Side getCurrentThreadType() {
		return EffectiveSide.get().isClient() ? Side.CLIENT : Side.SERVER;
	}

	@Override
	public boolean isDevEnv() {
		return !FMLLoader.getCurrent().isProduction();
	}

	@Override
	public Path getGameDirectory() {
		return FMLPaths.GAMEDIR.get();
	}

	@Override
	public Path getConfigDirectory() {
		return FMLPaths.CONFIGDIR.get();
	}

	@Override
	public Path getModsDirectory() {
		return FMLPaths.MODSDIR.get();
	}

	@Override
	public PlatformType getPlatformOf(ByteBuf buf) {
		return buf instanceof RegistryFriendlyByteBuf r && r.getConnectionType() == ConnectionType.NEOFORGE ? PlatformType.NEOFORGE : PlatformType.OTHER;
	}

	@Override
	public RegistryFriendlyByteBuf createBuffer(ByteBuf source, RegistryAccess access, PlatformType platformType) {
		return new RegistryFriendlyByteBuf(source, access, platformType == PlatformType.NEOFORGE ? ConnectionType.NEOFORGE : ConnectionType.OTHER);
	}

	@Override
	public Function<ByteBuf, RegistryFriendlyByteBuf> createDecorator(RegistryAccess access) {
		return RegistryFriendlyByteBuf.decorator(access, ConnectionType.NEOFORGE);
	}

	@Override
	public RegistryFriendlyByteBuf createKLibBuffer(ByteBuf source, RegistryAccess access, PlatformType platformType) {
		return new NeoKLibByteBuf(source, access, platformType == PlatformType.NEOFORGE ? ConnectionType.NEOFORGE : ConnectionType.OTHER);
	}

	@Override
	public RegistryFriendlyByteBuf createKLibBuffer(ByteBuf parent) {
		if (parent instanceof RegistryFriendlyByteBuf r) {
			return new NeoKLibByteBuf(parent, r.registryAccess(), r.getConnectionType());
		} else {
			return new NeoKLibByteBuf(parent, KLibBuiltInRegistries.getRegistryAccess(), ConnectionType.NEOFORGE);
		}
	}

	private static Object fix(Object value) {
		//noinspection UnstableApiUsage
		if (value instanceof ModAnnotation.EnumHolder holder) {
			return holder.value();
		} else if (value instanceof List<?> list) {
			var newList = new ArrayList<>(list.size());

			for (var v : list) {
				newList.add(fix(v));
			}

			return newList;
		} else {
			return value;
		}
	}

	@Override
	public void load(Class<? extends Annotation> annotation, Set<ElementType> elementTypes, ScannedAnnotationCallback callback) {
		var annotationType = Type.getType(annotation);
		var gameLayer = FMLLoader.getCurrent().getGameLayer();

		for (var mod : ModList.get().getMods()) {
			var owningFile = mod.getOwningFile();

			if (owningFile != null) {
				var file = owningFile.getFile();

				if (file != null) {
					ClassLoader classLoader = null;

					for (var ad : file.getScanResult().getAnnotations()) {
						if (elementTypes.contains(ad.targetType()) && ad.annotationType().equals(annotationType)) {
							try {
								if (classLoader == null) {
									classLoader = gameLayer.findLoader(owningFile.getFile().getId());
								}

								var data = new HashMap<String, Object>(ad.annotationData().size());

								for (var entry : ad.annotationData().entrySet()) {
									data.put(entry.getKey(), fix(entry.getValue()));
								}

								callback.accept(mod.getModId(), classLoader, new ScannedAnnotation(ad.annotationType(), ad.targetType(), ad.clazz(), ad.memberName(), data));
							} catch (Throwable ex) {
								throw new RuntimeException("Failed to process @" + annotation.getSimpleName() + " on " + ad.clazz().getClassName() + " in '" + mod.getDisplayName() + "' mod", ex);
							}
						}
					}
				}
			}
		}
	}

	@Override
	@Nullable
	public Path findFile(String... path) {
		for (var file : ModList.get().getModFiles()) {
			var uri = file.getFile().getContents().findFile(String.join("/", path)).orElse(null);

			if (uri != null) {
				try {
					return Path.of(uri);
				} catch (Exception ignored) {
				}
			}
		}

		return null;
	}

	@Override
	public List<PlatformModInfo> getModList() {
		var list = new ArrayList<PlatformModInfo>();

		for (var mod : ModList.get().getMods()) {
			list.add(new PlatformModInfo(mod.getModId(), mod.getDisplayName(), mod.getVersion().toString(), mod.getOwningFile().getFile().getFileName()));
		}

		return list;
	}

	@Override
	public boolean isModLoaded(String modId) {
		return ModList.get().isLoaded(modId);
	}

	@Override
	public Level getLevel(CommandSourceStack source) {
		return source.getUnsidedLevel();
	}

	@Override
	public AABB infiniteAABB() {
		return AABB.INFINITE;
	}

	@Override
	@Nullable
	public String getServerBrand(ReentrantBlockableEventLoop<?> environment) {
		return "neoforge";
	}

	@Override
	public void collectCustomRegistries(CustomRegistryCollector registry) {
		super.collectCustomRegistries(registry);
		ModLoader.postEvent(new CustomRegistryRegistryEvent(registry));
	}

	@Override
	public void collectDataTypes(DataTypeRegistry registry) {
		super.collectDataTypes(registry);
		ModLoader.postEvent(new DataTypeRegistryEvent(registry));
	}

	@Override
	public void collectDataTypeCommandInfos(DataTypeCommandInfoRegistry registry) {
		super.collectDataTypeCommandInfos(registry);
		ModLoader.postEvent(new DataTypeCommandInfoRegistryEvent(registry));
	}

	@Override
	public void collectInterpolationTypes(CustomRegistryTypeCollector<Interpolation> registry) {
		super.collectInterpolationTypes(registry);
		ModLoader.postEvent(new InterpolationTypeRegistryEvent(registry));
	}

	@Override
	public void collectShapeTypes(CustomRegistryTypeCollector<Shape> registry) {
		super.collectShapeTypes(registry);
		ModLoader.postEvent(new ShapeTypeRegistryEvent(registry));
	}

	@Override
	public void collectGradientTypes(CustomRegistryTypeCollector<Gradient> registry) {
		super.collectGradientTypes(registry);
		ModLoader.postEvent(new GradientTypeRegistryEvent(registry));
	}

	@Override
	public void collectBlockStatePaletteTypes(CustomRegistryTypeCollector<BlockStatePalette> registry) {
		super.collectBlockStatePaletteTypes(registry);
		ModLoader.postEvent(new BlockStatePaletteTypeRegistryEvent(registry));
	}

	@Override
	public void collectBlockCollectionTypes(CustomRegistryTypeCollector<BlockCollection> registry) {
		super.collectBlockCollectionTypes(registry);
		ModLoader.postEvent(new BlockCollectionTypeRegistryEvent(registry));
	}

	@Override
	public void collectBlockFilterTypes(CustomRegistryTypeCollector<BlockFilter> registry) {
		super.collectBlockFilterTypes(registry);
		ModLoader.postEvent(new BlockFilterTypeRegistryEvent(registry));
	}

	@Override
	public void collectEntityFilterTypes(CustomRegistryTypeCollector<EntityFilter> registry) {
		super.collectEntityFilterTypes(registry);
		ModLoader.postEvent(new EntityFilterTypeRegistryEvent(registry));
	}

	@Override
	public void collectEntityNumberTypes(CustomRegistryTypeCollector<EntityNumber> registry) {
		super.collectEntityNumberTypes(registry);
		ModLoader.postEvent(new EntityNumberTypeRegistryEvent(registry));
	}

	@Override
	public void collectKNumberTypes(CustomRegistryTypeCollector<KNumber> registry) {
		super.collectKNumberTypes(registry);
		ModLoader.postEvent(new KNumberTypeRegistryEvent(registry));
	}

	@Override
	public void collectKVectorTypes(CustomRegistryTypeCollector<KVector> registry) {
		super.collectKVectorTypes(registry);
		ModLoader.postEvent(new KVectorTypeRegistryEvent(registry));
	}

	@Override
	public void collectIconTypes(CustomRegistryTypeCollector<Icon> registry) {
		super.collectIconTypes(registry);
		ModLoader.postEvent(new IconTypeRegistryEvent(registry));
	}

	@Override
	public void collectBulkLevelModificationTypes(CustomRegistryTypeCollector<BulkLevelModification> registry) {
		super.collectBulkLevelModificationTypes(registry);
		ModLoader.postEvent(new BulkLevelModificationRegistryEvent(registry));
	}

	@Override
	public void collectVisualTypes(CustomRegistryTypeCollector<Visual> registry) {
		super.collectVisualTypes(registry);
		ModLoader.postEvent(new VisualTypeRegistryEvent(registry));
	}

	@Override
	public void collectVolumeTypes(CustomRegistryTypeCollector<Volume> registry) {
		super.collectVolumeTypes(registry);
		ModLoader.postEvent(new VolumeRegistryEvent(registry));
	}
}
