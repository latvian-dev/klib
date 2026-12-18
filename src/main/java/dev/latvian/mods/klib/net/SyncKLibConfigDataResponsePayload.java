package dev.latvian.mods.klib.net;

import dev.latvian.mods.klib.KLib;
import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.core.KLibExtensions;
import dev.latvian.mods.klib.platform.PlatformType;
import dev.latvian.mods.klib.registry.CustomRegistry;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;

public record SyncKLibConfigDataResponsePayload(
	PlatformType platformType
) implements CustomPayload {
	@AutoPacket(stage = AutoPacket.Stage.CONFIG, to = AutoPacket.To.SERVER)
	public static final CustomPayloadType<SyncKLibConfigDataResponsePayload> TYPE = CustomPayloadType.klib("sync_config_response", CompositeStreamCodec.of(
		PlatformType.STREAM_CODEC, SyncKLibConfigDataResponsePayload::platformType,
		SyncKLibConfigDataResponsePayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context context) {
		var listener = (ServerConfigurationPacketListenerImpl) context.listener();
		KLibExtensions.set(listener, 1, platformType);
		KLib.LOGGER.info(CustomRegistry.ALL.size() + " registries synced to " + listener.getOwner().name());
		context.finishTask(SyncKLibDataTask.TYPE);
	}
}
