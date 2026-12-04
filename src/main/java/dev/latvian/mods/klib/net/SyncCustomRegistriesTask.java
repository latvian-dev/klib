package dev.latvian.mods.klib.net;

import dev.latvian.mods.klib.KLib;
import dev.latvian.mods.klib.platform.PlatformHelper;
import dev.latvian.mods.klib.platform.PlatformType;
import dev.latvian.mods.klib.registry.CustomRegistry;
import dev.latvian.mods.klib.registry.CustomRegistryMetaInfo;
import dev.latvian.mods.klib.registry.CustomRegistryValueInfo;
import dev.latvian.mods.klib.util.GameUtils;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;

import java.util.ArrayList;
import java.util.function.Consumer;

public class SyncCustomRegistriesTask implements ConfigurationTask {
	public static final Type TYPE = new Type(KLib.ID + ":sync_custom_registries");

	public final PlatformType platformType;
	private final RegistryAccess.Frozen registryAccess;

	public SyncCustomRegistriesTask(ServerConfigurationPacketListenerImpl listener) {
		this.platformType = PlatformHelper.INSTANCE.getPlatform();
		this.registryAccess = GameUtils.getServer(listener).registryAccess();
	}

	@Override
	public void start(Consumer<Packet<?>> connection) {
		var metaList = new ArrayList<CustomRegistryMetaInfo>();
		var values = new ArrayList<CustomRegistryValueInfo>();

		for (var registry : CustomRegistry.ALL.values()) {
			metaList.add(registry.writeMeta());
			values.add(registry.writeValues(registryAccess, platformType));
		}

		connection.accept(new ClientboundCustomPayloadPacket(new SyncCustomRegistryMetaPayload(
			platformType,
			metaList,
			values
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
