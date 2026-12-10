package dev.latvian.mods.klib.registry;

import dev.latvian.mods.klib.util.CodeOrigin;

public interface CustomRegistryTypeCollector<T> {
	void register(CustomRegistryType<? extends T> type);

	default void register(String id, T unit) {
		var origin = CodeOrigin.capture();
		register(UnitType.create(id.intern(), new UnitType.UnitInstance<>(unit), origin));
	}
}
