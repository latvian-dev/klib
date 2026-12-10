package dev.latvian.mods.klib.entity.filter;

import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;
import dev.latvian.mods.klib.registry.CustomRegistryTypeEvent;

public class EntityFilterTypeRegistryEvent extends CustomRegistryTypeEvent<EntityFilter> {
	public EntityFilterTypeRegistryEvent(CustomRegistryTypeCollector<EntityFilter> registry) {
		super(registry);
	}
}
