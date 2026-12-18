package dev.latvian.mods.klib;

import dev.latvian.mods.klib.block.BlockStatePalette;
import dev.latvian.mods.klib.block.collection.BlockCollection;
import dev.latvian.mods.klib.block.filter.BlockFilter;
import dev.latvian.mods.klib.bulk.BulkLevelModification;
import dev.latvian.mods.klib.data.DataType;
import dev.latvian.mods.klib.data.DataTypeCommandInfoRegistry;
import dev.latvian.mods.klib.entity.filter.EntityFilter;
import dev.latvian.mods.klib.entity.number.EntityNumber;
import dev.latvian.mods.klib.gradient.Gradient;
import dev.latvian.mods.klib.icon.Icon;
import dev.latvian.mods.klib.interpolation.Interpolation;
import dev.latvian.mods.klib.knumber.KNumber;
import dev.latvian.mods.klib.kvector.KVector;
import dev.latvian.mods.klib.net.KLibNet;
import dev.latvian.mods.klib.net.S2CPacketBundleBuilder;
import dev.latvian.mods.klib.net.S2CPacketConsumer;
import dev.latvian.mods.klib.net.SyncKLibGameDataPayload;
import dev.latvian.mods.klib.platform.PlatformHelper;
import dev.latvian.mods.klib.registry.CustomRegistry;
import dev.latvian.mods.klib.registry.CustomRegistryCollector;
import dev.latvian.mods.klib.registry.CustomRegistryValueInfo;
import dev.latvian.mods.klib.shape.Shape;
import dev.latvian.mods.klib.visual.Visual;
import dev.latvian.mods.klib.volume.Volume;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;

public class KLib {
	public static final String ID = "klib";
	public static final String NAME = "KLib";
	public static final Logger LOGGER = LoggerFactory.getLogger(NAME);
	public static String VERSION = "dev";

	public static void setup() {
		var platform = PlatformHelper.INSTANCE;
		DataType.registerAll(platform::collectDataTypes);
		CustomRegistry.registerAll(platform::collectCustomRegistries);
		DataTypeCommandInfoRegistry.registerAll(platform::collectDataTypeCommandInfos);
		KLibNet.init();
	}

	public static void builtInRegistries(CustomRegistryCollector registry) {
		var platform = PlatformHelper.INSTANCE;
		registry.register(Interpolation.REGISTRY, platform::collectInterpolationTypes);
		registry.register(Shape.REGISTRY, platform::collectShapeTypes);
		registry.register(Gradient.REGISTRY, platform::collectGradientTypes);
		registry.register(BlockStatePalette.REGISTRY, platform::collectBlockStatePaletteTypes);
		registry.register(BlockCollection.REGISTRY, platform::collectBlockCollectionTypes);
		registry.register(BlockFilter.REGISTRY, platform::collectBlockFilterTypes);
		registry.register(EntityFilter.REGISTRY, platform::collectEntityFilterTypes);
		registry.register(EntityNumber.REGISTRY, platform::collectEntityNumberTypes);
		registry.register(KNumber.REGISTRY, platform::collectKNumberTypes);
		registry.register(KVector.REGISTRY, platform::collectKVectorTypes);
		registry.register(Icon.REGISTRY, platform::collectIconTypes);
		registry.register(BulkLevelModification.REGISTRY, platform::collectBulkLevelModificationTypes);
		registry.register(Visual.REGISTRY, platform::collectVisualTypes);
		registry.register(Volume.REGISTRY, platform::collectVolumeTypes);
	}

	public static void sync(Player player, S2CPacketConsumer packets, boolean replay) {
		int flags = 0;

		var registryAccess = player.registryAccess();
		var platformType = PlatformHelper.INSTANCE.getPlatform();
		var values = new ArrayList<CustomRegistryValueInfo>();

		for (var registry : CustomRegistry.ALL.values()) {
			values.add(registry.writeValues(registryAccess, platformType, replay));
		}

		packets.s2c(new SyncKLibGameDataPayload(flags, platformType, values));
	}

	public static void sync(ServerPlayer player, ServerLevel level, int type) {
		if (type == 0 || type == 3) {
			var builder = new S2CPacketBundleBuilder();
			sync(player, builder, false);
			builder.send(player);
		}
	}
}
