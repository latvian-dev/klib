package dev.latvian.mods.klib.icon;

import dev.latvian.mods.klib.color.Color;
import dev.latvian.mods.klib.registry.DynamicType;

public record SimpleColorIcon(Color color) implements ColorIcon {
	public static final DynamicType<Icon> TYPE = DynamicType.create(
		"color",
		"color",
		Color.CODEC,
		Color.STREAM_CODEC,
		SimpleColorIcon::new,
		SimpleColorIcon::color
	);

	@Override
	public DynamicType<Icon> type() {
		return TYPE;
	}
}
