package dev.latvian.mods.klib.registry;

import dev.latvian.mods.klib.util.CodeOrigin;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

@FunctionalInterface
public interface CustomRegistryCollector {
	record Entry<T>(CustomRegistry<T> registry, @Nullable Consumer<CustomRegistryTypeCollector<T>> callback, CodeOrigin origin) {
	}

	<T> void register(Entry<T> entry);

	default <T> void register(CustomRegistry<T> registry, @Nullable Consumer<CustomRegistryTypeCollector<T>> callback) {
		var origin = CodeOrigin.capture();
		register(new Entry<>(registry, callback, origin));
	}

	default <T> void register(CustomRegistry<T> registry) {
		var origin = CodeOrigin.capture();
		register(new Entry<>(registry, null, origin));
	}
}
