package dev.latvian.mods.klib.data;

@FunctionalInterface
public interface DataTypeRegistry {
	void register(DataType<?> dataType);
}
