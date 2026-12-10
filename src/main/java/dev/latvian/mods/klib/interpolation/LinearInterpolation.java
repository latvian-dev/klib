package dev.latvian.mods.klib.interpolation;

import dev.latvian.mods.klib.registry.UnitType;

public enum LinearInterpolation implements Interpolation {
	INSTANCE;

	public static final UnitType<Interpolation> TYPE = UnitType.create("linear", INSTANCE);

	@Override
	public UnitType<Interpolation> type() {
		return TYPE;
	}

	@Override
	public float interpolate(float x) {
		return x;
	}

	@Override
	public String toString() {
		return "linear";
	}

	@Override
	public boolean isLinear() {
		return true;
	}
}
