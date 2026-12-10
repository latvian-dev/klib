package dev.latvian.mods.klib.interpolation;

import dev.latvian.mods.klib.registry.DynamicType;
import dev.latvian.mods.klib.registry.Ref;
import org.jspecify.annotations.NonNull;

public record FlipXInterpolation(Ref<Interpolation> interpolation) implements Interpolation {
	public static final DynamicType<Interpolation> TYPE = DynamicType.create(
		"flip_x",
		"interpolation",
		Interpolation.CODEC,
		Interpolation.STREAM_CODEC,
		FlipXInterpolation::new,
		FlipXInterpolation::interpolation
	);

	@Override
	public DynamicType<Interpolation> type() {
		return TYPE;
	}

	@Override
	public float interpolate(float x) {
		return interpolation.value().interpolate(1F - x);
	}

	@Override
	public @NonNull String toString() {
		return "FlipX[" + interpolation + "]";
	}
}
