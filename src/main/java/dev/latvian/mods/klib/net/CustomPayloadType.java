package dev.latvian.mods.klib.net;

import dev.latvian.mods.klib.util.Cast;
import dev.latvian.mods.klib.util.CodeOrigin;
import dev.latvian.mods.klib.util.ID;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;

@SuppressWarnings("unused")
public record CustomPayloadType<T extends CustomPayload>(CustomPacketPayload.Type<T> type, StreamCodec<ByteBuf, T> streamCodec, CodeOrigin origin) {
	private static <T extends CustomPayload> CustomPayloadType<T> create(Identifier id, StreamCodec<? extends ByteBuf, T> streamCodec, CodeOrigin origin) {
		return new CustomPayloadType<>(new CustomPacketPayload.Type<>(id), Cast.to(streamCodec), origin);
	}

	@ApiStatus.Internal
	public static <T extends CustomPayload> CustomPayloadType<T> klib(String path, StreamCodec<? extends ByteBuf, T> streamCodec) {
		var origin = CodeOrigin.capture();
		return create(ID.klib(path), streamCodec, origin);
	}

	@ApiStatus.Internal
	public static <T extends CustomPayload> CustomPayloadType<T> vidlib(String path, StreamCodec<? extends ByteBuf, T> streamCodec) {
		var origin = CodeOrigin.capture();
		return create(ID.vidlib(path), streamCodec, origin);
	}

	public static <T extends CustomPayload> CustomPayloadType<T> video(String path, StreamCodec<? extends ByteBuf, T> streamCodec) {
		var origin = CodeOrigin.capture();
		return create(ID.video(path), streamCodec, origin);
	}

	public static <T extends CustomPayload> CustomPayloadType<T> custom(Identifier id, StreamCodec<? extends ByteBuf, T> streamCodec) {
		var origin = CodeOrigin.capture();
		return create(id, streamCodec, origin);
	}
}
