package dev.latvian.mods.klib.volume;

import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;
import dev.latvian.mods.klib.registry.CustomRegistryTypeEvent;

public class VolumeRegistryEvent extends CustomRegistryTypeEvent<Volume> {
	public VolumeRegistryEvent(CustomRegistryTypeCollector<Volume> registry) {
		super(registry);
	}
}
