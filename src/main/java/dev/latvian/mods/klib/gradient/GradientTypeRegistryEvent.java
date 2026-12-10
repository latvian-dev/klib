package dev.latvian.mods.klib.gradient;

import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;
import dev.latvian.mods.klib.registry.CustomRegistryTypeEvent;

public class GradientTypeRegistryEvent extends CustomRegistryTypeEvent<Gradient> {
	public GradientTypeRegistryEvent(CustomRegistryTypeCollector<Gradient> callback) {
		super(callback);
	}
}