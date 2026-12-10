package dev.latvian.mods.klib.registry;

import dev.latvian.mods.klib.util.CodeOrigin;
import io.netty.buffer.ByteBuf;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

@FunctionalInterface
public interface CustomRegistryCollector {
	record Entry<B extends ByteBuf, T>(CustomRegistry<B, T> registry, @Nullable Consumer<CustomRegistryTypeCollector<B, T>> callback, CodeOrigin origin) {
	}

	<B extends ByteBuf, T> void register(Entry<B, T> entry);

	default <B extends ByteBuf, T> void register(CustomRegistry<B, T> registry, @Nullable Consumer<CustomRegistryTypeCollector<B, T>> callback) {
		var origin = CodeOrigin.capture();
		register(new Entry<>(registry, callback, origin));
	}

	default <B extends ByteBuf, T> void register(CustomRegistry<B, T> registry) {
		var origin = CodeOrigin.capture();
		register(new Entry<>(registry, null, origin));
	}
}
