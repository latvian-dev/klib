package dev.latvian.mods.klib.data;

import org.jspecify.annotations.Nullable;

public interface NumberDataType {
	@Nullable
	Number toNumber(DataType<?> type);
}
