package dev.latvian.mods.klib.icon;

import dev.latvian.mods.klib.registry.UnitType;

public enum EmptyIcon implements Icon {
	INSTANCE;

	@Override
	public UnitType<Icon> type() {
		return EMPTY;
	}

	@Override
	public String toString() {
		return "empty";
	}
}
