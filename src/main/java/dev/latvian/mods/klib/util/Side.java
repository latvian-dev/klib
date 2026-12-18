package dev.latvian.mods.klib.util;

import com.mojang.serialization.Codec;
import dev.latvian.mods.klib.codec.KLibCodecs;
import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.klib.data.DataType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.EnumSet;

public enum Side {
	CLIENT,
	SERVER;

	public static final Side[] VALUES = values();
	public static final EnumSet<Side> BOTH_SIDES = EnumSet.of(Side.CLIENT, Side.SERVER);
	public static final Codec<Side> CODEC = KLibCodecs.anyEnum(VALUES);
	public static final StreamCodec<ByteBuf, Side> STREAM_CODEC = KLibStreamCodecs.anyEnum(VALUES);
	public static final DataType<Side> DATA_TYPE = DataType.of("side", CODEC, STREAM_CODEC);

	public boolean isClient() {
		return this == CLIENT;
	}

	public boolean isServer() {
		return this == SERVER;
	}
}
