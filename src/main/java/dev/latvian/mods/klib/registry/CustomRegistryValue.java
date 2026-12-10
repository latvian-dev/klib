package dev.latvian.mods.klib.registry;

public interface CustomRegistryValue<T> extends WithKey, WithRef<T>, RefOptimizer<T>, CustomRegistryOwnTypeProvider<T> {
	CustomRegistry<T> getRegistry();

	@Override
	default String optionalKey() {
		return getRegistry().getKey((T) this);
	}

	@Override
	default Ref<T> ref() {
		var type = type();
		return type instanceof UnitType<?> ? (UnitType<T>) type : getRegistry().valueRef((T) this);
	}
}
