package dev.latvian.mods.klib.registry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.latvian.mods.klib.codec.OptionalDefaultStreamCodec;
import dev.latvian.mods.klib.util.Cast;
import dev.latvian.mods.klib.util.CodeOrigin;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;

public final class DynamicType<V> extends CustomRegistryType<V> {
	private static <V, D extends V> DynamicType<V> create(String id, MapCodec<D> mapCodec, StreamCodec<? super RegistryFriendlyByteBuf, D> streamCodec, CodeOrigin origin) {
		return new DynamicType<>(id.intern(), Cast.to(mapCodec), Cast.to(streamCodec), origin);
	}

	public static <V, D extends V> DynamicType<V> create(String id, MapCodec<D> mapCodec, StreamCodec<? super RegistryFriendlyByteBuf, D> streamCodec) {
		var origin = CodeOrigin.capture();
		return create(id.intern(), mapCodec, streamCodec, origin);
	}

	public static <V, D extends V, T> DynamicType<V> create(String id, String fieldName, Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec, Function<T, D> factory, Function<D, T> getter) {
		var origin = CodeOrigin.capture();
		MapCodec<D> dCodec = RecordCodecBuilder.mapCodec(instance -> instance.group(codec.fieldOf(fieldName).forGetter(getter)).apply(instance, factory));
		StreamCodec<? super RegistryFriendlyByteBuf, D> dStreamCodec = streamCodec.map(factory, getter);
		return create(id, dCodec, dStreamCodec, origin);
	}

	public static <V, D extends V, T> DynamicType<V> create(String id, String fieldName, Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec, Function<T, D> factory, Function<D, T> getter, T defaultValue) {
		var origin = CodeOrigin.capture();
		MapCodec<D> dCodec = RecordCodecBuilder.mapCodec(instance -> instance.group(codec.optionalFieldOf(fieldName, defaultValue).forGetter(getter)).apply(instance, factory));
		StreamCodec<? super RegistryFriendlyByteBuf, D> dStreamCodec = new OptionalDefaultStreamCodec<>(streamCodec, defaultValue).map(factory, getter);
		return create(id, dCodec, dStreamCodec, origin);
	}

	@Nullable
	public static <P> P getDynamicTypeProperty(@Nullable Object value, int property, Class<P> type) {
		if (value instanceof DynamicTypePropertyProvider provider) {
			return provider.getDynamicTypeProperty(property, type);
		} else if (value instanceof Ref<?> ref && ref.value() instanceof DynamicTypePropertyProvider provider) {
			return provider.getDynamicTypeProperty(property, type);
		} else {
			return null;
		}
	}

	private DynamicType(String key, MapCodec<V> mapCodec, StreamCodec<? super RegistryFriendlyByteBuf, V> streamCodec, CodeOrigin origin) {
		super(key, origin);
		this.mapCodec = mapCodec;
		this.streamCodec = streamCodec;
	}

	public DynamicType<V> version(int version) {
		this.version = version;
		return this;
	}

	public DynamicType<V> backwardsCompatibility(int version, StreamCodec<? super RegistryFriendlyByteBuf, V> streamCodec) {
		throw new IllegalStateException("Not yet implemented");
	}

	@Override
	public DynamicType<V> type() {
		return this;
	}
}