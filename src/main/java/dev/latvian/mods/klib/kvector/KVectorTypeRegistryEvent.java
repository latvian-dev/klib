package dev.latvian.mods.klib.kvector;

import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;
import dev.latvian.mods.klib.registry.CustomRegistryTypeEvent;

public class KVectorTypeRegistryEvent extends CustomRegistryTypeEvent<KVector> {
	public KVectorTypeRegistryEvent(CustomRegistryTypeCollector<KVector> registry) {
		super(registry);
	}
}
