package dev.latvian.mods.klib.registry;

import dev.latvian.mods.klib.util.CodeOrigin;
import io.netty.buffer.ByteBuf;

public interface CustomRegistryTypeCollector<B extends ByteBuf, T> {
	void register(CustomRegistryType<B, T> type);

	default void register(String id, T unit) {
		var origin = CodeOrigin.capture();
		register(UnitType.create(id.intern(), new UnitType.UnitInstance<>(unit), origin));
	}
}
