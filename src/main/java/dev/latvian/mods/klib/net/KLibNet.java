package dev.latvian.mods.klib.net;

import dev.latvian.mods.klib.KLib;
import dev.latvian.mods.klib.auto.AutoHelper;
import dev.latvian.mods.klib.util.GameUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import org.apache.commons.lang3.mutable.MutableObject;

import java.lang.annotation.ElementType;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public interface KLibNet {
	List<Function<ServerConfigurationPacketListenerImpl, ConfigurationTask>> CONFIG_TASKS = new ArrayList<>();
	Map<Identifier, AutoPacket.ScanData<?>> PAYLOAD_TYPES = new Object2ObjectOpenHashMap<>();
	Map<Identifier, StreamCodec<? super FriendlyByteBuf, ?>> C2S_CONFIG_PACKETS = new Object2ObjectOpenHashMap<>();
	Map<Identifier, StreamCodec<? super RegistryFriendlyByteBuf, ?>> C2S_GAME_PACKETS = new Object2ObjectOpenHashMap<>();
	Map<Identifier, StreamCodec<? super FriendlyByteBuf, ?>> S2C_CONFIG_PACKETS = new Object2ObjectOpenHashMap<>();
	Map<Identifier, StreamCodec<? super RegistryFriendlyByteBuf, ?>> S2C_GAME_PACKETS = new Object2ObjectOpenHashMap<>();
	MutableObject<BiConsumer<CustomPayload, Context>> PACKET_HANDLER = new MutableObject<>(CustomPayload::handleAsync);

	static void registerTask(Function<Context, ConfigurationTask> task) {
		CONFIG_TASKS.add(listener -> task.apply(new ServerContext(GameUtils.getServer(listener), listener)));
	}

	static void registerTask(Supplier<ConfigurationTask> task) {
		CONFIG_TASKS.add(_ -> task.get());
	}

	static void init() {
		registerTask(SyncKLibDataTask::new);

		AutoHelper.load(AutoPacket.class, EnumSet.of(ElementType.FIELD), (_, classLoader, annotation) -> {
			var initializedClass = annotation.initClass(classLoader);

			if (annotation.getStaticFieldValue(initializedClass) instanceof CustomPayloadType<?> type) {
				var stage = annotation.getEnumValues(AutoPacket.Stage.class, "stage", AutoPacket.Stage.DEFAULT);
				var to = annotation.getEnumValues(AutoPacket.To.class, "to", AutoPacket.To.DEFAULT);

				var data = new AutoPacket.ScanData<>(
					initializedClass.getName(),
					type,
					stage,
					to
				);

				var id = type.type().id();
				var dup = PAYLOAD_TYPES.put(id, data);

				if (dup != null) {
					KLib.LOGGER.error("Duplicate AutoPacket '" + id + "' " + data.className() + " and " + dup.className());
					return;
				}

				if (data.stage().contains(AutoPacket.Stage.CONFIG) && data.to().contains(AutoPacket.To.SERVER)) {
					C2S_CONFIG_PACKETS.put(id, data.type().streamCodec());
				}

				if (data.stage().contains(AutoPacket.Stage.CONFIG) && data.to().contains(AutoPacket.To.CLIENT)) {
					S2C_CONFIG_PACKETS.put(id, data.type().streamCodec());
				}

				if (data.stage().contains(AutoPacket.Stage.GAME) && data.to().contains(AutoPacket.To.SERVER)) {
					C2S_GAME_PACKETS.put(id, data.type().streamCodec());
				}

				if (data.stage().contains(AutoPacket.Stage.GAME) && data.to().contains(AutoPacket.To.CLIENT)) {
					S2C_GAME_PACKETS.put(id, data.type().streamCodec());
				}
			}
		});
	}
}
