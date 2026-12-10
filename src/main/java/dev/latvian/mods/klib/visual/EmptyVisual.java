package dev.latvian.mods.klib.visual;

import dev.latvian.mods.klib.registry.UnitType;

public enum EmptyVisual implements Visual {
	INSTANCE;

	@Override
	public UnitType<Visual> type() {
		return EMPTY;
	}

	@Override
	public String toString() {
		return "empty";
	}
}
