package dev.latvian.mods.klib.util;

import dev.latvian.mods.klib.data.DataType;
import net.minecraft.util.StringRepresentable;

public enum ScreenCorner implements StringRepresentable {
	TOP_LEFT("top_left"),
	TOP_RIGHT("top_right"),
	BOTTOM_LEFT("bottom_left"),
	BOTTOM_RIGHT("bottom_right");

	public static final ScreenCorner[] VALUES = values();
	public static final DataType<ScreenCorner> DATA_TYPE = DataType.of("screen_corner", VALUES);

	private final String name;

	ScreenCorner(String name) {
		this.name = name;
	}

	@Override
	public String getSerializedName() {
		return name;
	}
}
