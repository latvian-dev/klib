package dev.latvian.mods.klib.net;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.klib.platform.PlatformHelper;
import dev.latvian.mods.klib.platform.PlatformType;
import dev.latvian.mods.klib.registry.CustomRegistryValueInfo;
import net.minecraft.network.codec.ByteBufCodecs;
import org.intellij.lang.annotations.MagicConstant;

import java.util.List;

public record SyncKLibGameDataPayload(
	@MagicConstant(flagsFromClass = SyncKLibGameDataPayload.class) int flags,
	PlatformType platformType,
	List<CustomRegistryValueInfo> values
) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<SyncKLibGameDataPayload> TYPE = CustomPayloadType.klib("sync_game", CompositeStreamCodec.of(
		ByteBufCodecs.VAR_INT, SyncKLibGameDataPayload::flags,
		PlatformType.STREAM_CODEC, SyncKLibGameDataPayload::platformType,
		KLibStreamCodecs.listOf(CustomRegistryValueInfo.STREAM_CODEC), SyncKLibGameDataPayload::values,
		SyncKLibGameDataPayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		PlatformHelper.INSTANCE.handleGameSync(this, ctx);
	}
}
