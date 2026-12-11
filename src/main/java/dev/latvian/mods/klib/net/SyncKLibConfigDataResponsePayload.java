package dev.latvian.mods.klib.net;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.platform.PlatformType;
import dev.latvian.mods.klib.util.ID;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SyncKLibConfigDataResponsePayload(PlatformType platformType) implements CustomPacketPayload {
	public static final Type<SyncKLibConfigDataResponsePayload> TYPE = new Type<>(ID.klib("sync_config_response"));

	public static final StreamCodec<ByteBuf, SyncKLibConfigDataResponsePayload> STREAM_CODEC = CompositeStreamCodec.of(
		PlatformType.STREAM_CODEC, SyncKLibConfigDataResponsePayload::platformType,
		SyncKLibConfigDataResponsePayload::new
	);

	@Override
	public Type<SyncKLibConfigDataResponsePayload> type() {
		return TYPE;
	}
}
