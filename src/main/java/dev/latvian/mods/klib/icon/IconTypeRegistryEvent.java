package dev.latvian.mods.klib.icon;

import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;
import dev.latvian.mods.klib.registry.CustomRegistryTypeEvent;

public class IconTypeRegistryEvent extends CustomRegistryTypeEvent<Icon> {
	public IconTypeRegistryEvent(CustomRegistryTypeCollector<Icon> registry) {
		super(registry);
	}
}