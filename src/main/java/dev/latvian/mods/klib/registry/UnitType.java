package dev.latvian.mods.klib.registry;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import dev.latvian.mods.klib.util.CodeOrigin;
import net.minecraft.network.codec.StreamCodec;

import java.util.function.Function;

public final class UnitType<V> extends CustomRegistryType<V> implements Ref<V>, CustomRegistryOwnTypeProvider<V> {
	public record UnitInstance<V>(V value) implements Function<UnitType<V>, V> {
		@Override
		public V apply(UnitType<V> type) {
			return value;
		}
	}

	static <V> UnitType<V> create(String id, Function<UnitType<V>, V> instance, CodeOrigin origin) {
		return new UnitType<>(id.intern(), instance, origin);
	}

	public static <V> UnitType<V> create(String id, Function<UnitType<V>, V> instance) {
		var origin = CodeOrigin.capture();
		return create(id, instance, origin);
	}

	public static <V> UnitType<V> create(String id, V instance) {
		var origin = CodeOrigin.capture();
		return create(id, new UnitInstance<>(instance), origin);
	}

	private final V instance;
	private final DataResult<String> unitKeyResult;

	private UnitType(String key, Function<UnitType<V>, V> factory, CodeOrigin origin) {
		super(key, origin);
		this.instance = factory.apply(this);
		this.mapCodec = MapCodec.unit(instance);
		this.streamCodec = StreamCodec.unit(instance);
		this.unitKeyResult = DataResult.success(key);
	}

	@Override
	public UnitType<V> type() {
		return this;
	}

	@Override
	public UnitType<V> unit() {
		return this;
	}

	@Override
	public boolean isUnit() {
		return true;
	}

	@Override
	public V optionalValue() {
		return instance;
	}

	@Override
	public V value() {
		return instance;
	}

	@Override
	public Ref<V> optimizedRef() {
		return this;
	}

	@Override
	@SuppressWarnings("StringEquality")
	public boolean equals(Object obj) {
		if (obj instanceof CustomRegistryType<?> ut) {
			return key == ut.key;
		} else if (obj instanceof Ref<?> ref) {
			return key == ref.optionalKey();
		} else {
			return false;
		}
	}

	@Override
	public DataResult<String> unitKeyResult() {
		if (instance instanceof PrefersDirectCodec p && p.getPrefersDirectCodec()) {
			return PrefersDirectCodec.ERROR;
		}

		return unitKeyResult;
	}
}