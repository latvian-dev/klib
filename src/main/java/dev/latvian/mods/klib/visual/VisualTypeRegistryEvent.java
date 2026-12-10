package dev.latvian.mods.klib.visual;

import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;
import dev.latvian.mods.klib.registry.CustomRegistryTypeEvent;

public class VisualTypeRegistryEvent extends CustomRegistryTypeEvent<Visual> {
	public VisualTypeRegistryEvent(CustomRegistryTypeCollector<Visual> registry) {
		super(registry);
	}
}