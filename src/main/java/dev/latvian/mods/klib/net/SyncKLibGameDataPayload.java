package dev.latvian.mods.klib.net;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.klib.platform.PlatformType;
import dev.latvian.mods.klib.registry.CustomRegistryValueInfo;
import dev.latvian.mods.klib.util.ID;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

public record SyncKLibGameDataPayload(
	PlatformType platformType,
	List<CustomRegistryValueInfo> values
) implements CustomPacketPayload {
	public static final Type<SyncKLibGameDataPayload> TYPE = new Type<>(ID.klib("sync_game"));

	public static final StreamCodec<ByteBuf, SyncKLibGameDataPayload> STREAM_CODEC = CompositeStreamCodec.of(
		PlatformType.STREAM_CODEC, SyncKLibGameDataPayload::platformType,
		KLibStreamCodecs.listOf(CustomRegistryValueInfo.STREAM_CODEC), SyncKLibGameDataPayload::values,
		SyncKLibGameDataPayload::new
	);

	@Override
	public Type<SyncKLibGameDataPayload> type() {
		return TYPE;
	}
}
