package dev.latvian.mods.klib.core.api.bukkit;

import dev.latvian.mods.klib.KLibBuiltInRegistries;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public interface KLibClientboundCustomPayloadPacket {
	Set<String> NAMESPACES = new HashSet<>(Set.of("klib", "vidlib", "video"));

	MethodHandle DISCARDED = findDiscarded();

	@SuppressWarnings("rawtypes")
	Map<Class<?>, Optional<StreamCodec>> CLASS_CACHE = new Reference2ObjectOpenHashMap<>();

	@Nullable
	private static MethodHandle findDiscarded() {
		try {
			var bukkitConstructorType = MethodType.methodType(void.class, Identifier.class, byte[].class);
			return MethodHandles.lookup().findConstructor(DiscardedPayload.class, bukkitConstructorType);
		} catch (Exception ignored) {
			return null;
		}
	}

	@SuppressWarnings("rawtypes")
	private static Optional<StreamCodec> findCodec(Class<?> cls) {
		synchronized (CLASS_CACHE) {
			return CLASS_CACHE.computeIfAbsent(cls, KLibClientboundCustomPayloadPacket::findCodec0);
		}
	}

	@SuppressWarnings("rawtypes")
	private static Optional<StreamCodec> findCodec0(Class<?> cls) {
		var fields = cls.getDeclaredFields();
		var lookup = MethodHandles.lookup();
		var mt = MethodType.methodType(StreamCodec.class);

		for (var field : fields) {
			try {
				return Optional.ofNullable((StreamCodec) lookup.findVirtual(field.getType(), "streamCodec", mt)
					.invoke(lookup.unreflectGetter(field).invoke()));
			} catch (Throwable ignored) {
			}
		}

		for (var field : fields) {
			try {
				return Optional.ofNullable((StreamCodec) lookup.unreflectGetter(field).invokeExact());
			} catch (Throwable ignored) {
			}
		}

		return Optional.empty();
	}

	@SuppressWarnings({"unchecked", "SimplifyOptionalCallChains"})
	static CustomPacketPayload wrap(CustomPacketPayload payload) {
		if (DISCARDED == null || payload instanceof DiscardedPayload || !NAMESPACES.contains(payload.type().id().getNamespace())) {
			return payload;
		}

		var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), KLibBuiltInRegistries.SERVER_REGISTRY_ACCESS);

		try {
			var codec = findCodec(payload.getClass()).orElse(null);

			if (codec != null) {
				codec.encode(buf, payload);
			}

			var id = payload.type().id();
			var data = new byte[buf.readableBytes()];
			buf.readBytes(data);
			return (DiscardedPayload) DISCARDED.invokeExact(id, data);
		} catch (Throwable ignored) {
			return payload;
		} finally {
			buf.release();
		}
	}
}
