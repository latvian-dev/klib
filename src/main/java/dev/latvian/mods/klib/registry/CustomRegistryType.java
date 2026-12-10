package dev.latvian.mods.klib.registry;

import com.mojang.serialization.MapCodec;
import dev.latvian.mods.klib.util.CodeOrigin;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.Nullable;

import java.util.concurrent.atomic.AtomicInteger;

public abstract sealed class CustomRegistryType<V> implements WithKey, CustomRegistryOwnTypeProvider<V> permits UnitType, DynamicType {
	private static final AtomicInteger PROPERTY_ID_FACTORY = new AtomicInteger(0);

	public static int newPropertyId() {
		return PROPERTY_ID_FACTORY.incrementAndGet();
	}

	protected final String key;
	protected final CodeOrigin origin;
	protected MapCodec<V> mapCodec;
	protected StreamCodec<? super RegistryFriendlyByteBuf, V> streamCodec;
	protected int version;
	private Int2ObjectMap<Object> properties;

	CustomRegistryType(String key, CodeOrigin origin) {
		this.key = key;
		this.origin = origin;
		this.version = 1;
	}

	@Override
	public CustomRegistryType<V> type() {
		return this;
	}

	@Override
	public String key() {
		return key;
	}

	@Override
	public String optionalKey() {
		return key;
	}

	public CodeOrigin origin() {
		return origin;
	}

	public MapCodec<V> mapCodec() {
		return mapCodec;
	}

	public StreamCodec<? super RegistryFriendlyByteBuf, V> streamCodec() {
		return streamCodec;
	}

	@Nullable
	public UnitType<V> unit() {
		return null;
	}

	public boolean isUnit() {
		return false;
	}

	public int version() {
		return version;
	}

	public void setDynamicTypeProperty(int key, @Nullable Object value) {
		if (value == null) {
			if (properties != null) {
				properties.remove(key);

				if (properties.isEmpty()) {
					properties = null;
				}
			}
		} else {
			if (properties == null) {
				properties = new Int2ObjectArrayMap<>(3);
			}

			properties.put(key, value);
		}
	}

	@Override
	@Nullable
	public <P> P getDynamicTypeProperty(int property, Class<P> type) {
		var value = properties == null ? null : properties.get(property);

		if (type.isInstance(value)) {
			return (P) value;
		}

		return null;
	}

	@Override
	public String toString() {
		return key;
	}

	@Override
	public int hashCode() {
		return key.hashCode();
	}
}
