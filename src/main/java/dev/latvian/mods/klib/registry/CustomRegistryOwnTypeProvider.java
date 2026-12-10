package dev.latvian.mods.klib.registry;

import org.jspecify.annotations.Nullable;

public interface CustomRegistryOwnTypeProvider<T> extends DynamicTypePropertyProvider {
	@Nullable
	default CustomRegistryType<T> type() {
		return null;
	}

	@Override
	@Nullable
	default <P> P getDynamicTypeProperty(int property, Class<P> type) {
		if (type() instanceof DynamicType<?> dynamicType) {
			return dynamicType.getDynamicTypeProperty(property, type);
		}

		return null;
	}
}
