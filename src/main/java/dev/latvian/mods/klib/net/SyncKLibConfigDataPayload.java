package dev.latvian.mods.klib.net;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.klib.platform.PlatformHelper;
import dev.latvian.mods.klib.platform.PlatformType;
import dev.latvian.mods.klib.registry.CustomRegistryMetaInfo;
import net.minecraft.network.codec.ByteBufCodecs;
import org.intellij.lang.annotations.MagicConstant;

import java.util.List;

public record SyncKLibConfigDataPayload(
	@MagicConstant(flagsFromClass = SyncKLibConfigDataPayload.class) int flags,
	PlatformType platformType,
	List<String> dataTypes,
	List<CustomRegistryMetaInfo> registries
) implements CustomPayload {
	@AutoPacket(stage = AutoPacket.Stage.CONFIG)
	public static final CustomPayloadType<SyncKLibConfigDataPayload> TYPE = CustomPayloadType.klib("sync_config", CompositeStreamCodec.of(
		ByteBufCodecs.VAR_INT, SyncKLibConfigDataPayload::flags,
		PlatformType.STREAM_CODEC, SyncKLibConfigDataPayload::platformType,
		KLibStreamCodecs.listOf(KLibStreamCodecs.INTERN_STRING), SyncKLibConfigDataPayload::dataTypes,
		KLibStreamCodecs.listOf(CustomRegistryMetaInfo.STREAM_CODEC), SyncKLibConfigDataPayload::registries,
		SyncKLibConfigDataPayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		PlatformHelper.INSTANCE.handleConfigSync(this, ctx);
	}
}
