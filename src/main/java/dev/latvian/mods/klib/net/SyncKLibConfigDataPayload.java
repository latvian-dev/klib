package dev.latvian.mods.klib.net;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.klib.platform.PlatformType;
import dev.latvian.mods.klib.registry.CustomRegistryMetaInfo;
import dev.latvian.mods.klib.util.ID;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.intellij.lang.annotations.MagicConstant;

import java.util.List;

public record SyncKLibConfigDataPayload(
	@MagicConstant(flagsFromClass = SyncKLibConfigDataPayload.class) int flags,
	PlatformType platformType,
	List<String> dataTypes,
	List<CustomRegistryMetaInfo> registries
) implements CustomPacketPayload {
	public static final Type<SyncKLibConfigDataPayload> TYPE = new Type<>(ID.klib("sync_config"));

	public static final StreamCodec<ByteBuf, SyncKLibConfigDataPayload> STREAM_CODEC = CompositeStreamCodec.of(
		ByteBufCodecs.VAR_INT, SyncKLibConfigDataPayload::flags,
		PlatformType.STREAM_CODEC, SyncKLibConfigDataPayload::platformType,
		KLibStreamCodecs.listOf(KLibStreamCodecs.INTERN_STRING), SyncKLibConfigDataPayload::dataTypes,
		KLibStreamCodecs.listOf(CustomRegistryMetaInfo.STREAM_CODEC), SyncKLibConfigDataPayload::registries,
		SyncKLibConfigDataPayload::new
	);

	@Override
	public Type<SyncKLibConfigDataPayload> type() {
		return TYPE;
	}
}
