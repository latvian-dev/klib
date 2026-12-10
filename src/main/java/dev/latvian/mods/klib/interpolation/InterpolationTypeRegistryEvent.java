package dev.latvian.mods.klib.interpolation;

import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;
import dev.latvian.mods.klib.registry.CustomRegistryTypeEvent;

public class InterpolationTypeRegistryEvent extends CustomRegistryTypeEvent<Interpolation> {
	public InterpolationTypeRegistryEvent(CustomRegistryTypeCollector<Interpolation> callback) {
		super(callback);
	}
}
