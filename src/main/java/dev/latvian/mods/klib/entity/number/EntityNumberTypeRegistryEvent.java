package dev.latvian.mods.klib.entity.number;

import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;
import dev.latvian.mods.klib.registry.CustomRegistryTypeEvent;

public class EntityNumberTypeRegistryEvent extends CustomRegistryTypeEvent<EntityNumber> {
	public EntityNumberTypeRegistryEvent(CustomRegistryTypeCollector<EntityNumber> registry) {
		super(registry);
	}
}
