package dev.latvian.mods.klib.net;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.klib.platform.PlatformType;
import dev.latvian.mods.klib.registry.CustomRegistryMetaInfo;
import dev.latvian.mods.klib.registry.CustomRegistryValueInfo;
import dev.latvian.mods.klib.util.ID;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

public record SyncCustomRegistryMetaPayload(PlatformType platformType, List<CustomRegistryMetaInfo> registries, List<CustomRegistryValueInfo> values) implements CustomPacketPayload {
	public static final Type<SyncCustomRegistryMetaPayload> TYPE = new Type<>(ID.klib("sync_custom_registry_meta"));

	public static final StreamCodec<ByteBuf, SyncCustomRegistryMetaPayload> STREAM_CODEC = CompositeStreamCodec.of(
		PlatformType.STREAM_CODEC, SyncCustomRegistryMetaPayload::platformType,
		KLibStreamCodecs.listOf(CustomRegistryMetaInfo.STREAM_CODEC), SyncCustomRegistryMetaPayload::registries,
		KLibStreamCodecs.listOf(CustomRegistryValueInfo.STREAM_CODEC), SyncCustomRegistryMetaPayload::values,
		SyncCustomRegistryMetaPayload::new
	);

	@Override
	public Type<SyncCustomRegistryMetaPayload> type() {
		return TYPE;
	}
}
