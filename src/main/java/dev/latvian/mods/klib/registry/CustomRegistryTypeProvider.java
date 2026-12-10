package dev.latvian.mods.klib.registry;

import org.jspecify.annotations.Nullable;

import java.util.function.Function;

@FunctionalInterface
public interface CustomRegistryTypeProvider<T> extends Function<T, @Nullable CustomRegistryType<T>> {
	@Override
	@Nullable
	CustomRegistryType<T> apply(T value);
}
