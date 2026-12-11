package dev.latvian.mods.klib.net;

import dev.latvian.mods.klib.KLib;
import dev.latvian.mods.klib.data.DataType;
import dev.latvian.mods.klib.platform.PlatformHelper;
import dev.latvian.mods.klib.platform.PlatformType;
import dev.latvian.mods.klib.registry.CustomRegistry;
import dev.latvian.mods.klib.registry.CustomRegistryMetaInfo;
import dev.latvian.mods.klib.util.GameUtils;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;

import java.util.ArrayList;
import java.util.function.Consumer;

public class SyncKLibDataTask implements ConfigurationTask {
	public static final Type TYPE = new Type(KLib.ID + ":sync");

	public final PlatformType platformType;
	private final RegistryAccess.Frozen registryAccess;

	public SyncKLibDataTask(ServerConfigurationPacketListenerImpl listener) {
		this.platformType = PlatformHelper.INSTANCE.getPlatform();
		this.registryAccess = GameUtils.getServer(listener).registryAccess();
	}

	@Override
	public void start(Consumer<Packet<?>> connection) {
		var dataTypes = DataType.getAll().stream().map(DataType::key).toList();

		var metaList = new ArrayList<CustomRegistryMetaInfo>();

		for (var registry : CustomRegistry.ALL.values()) {
			metaList.add(registry.writeMeta());
		}

		connection.accept(new ClientboundCustomPayloadPacket(new SyncKLibConfigDataPayload(
			platformType,
			dataTypes,
			metaList
		)));
	}

	@Override
	public Type type() {
		return TYPE;
	}

	@Override
	public boolean tick() {
		return platformType == PlatformType.BUKKIT;
	}
}
