package dev.latvian.mods.klib.shape;

import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;
import dev.latvian.mods.klib.registry.CustomRegistryTypeEvent;

public class ShapeTypeRegistryEvent extends CustomRegistryTypeEvent<Shape> {
	public ShapeTypeRegistryEvent(CustomRegistryTypeCollector<Shape> callback) {
		super(callback);
	}
}
