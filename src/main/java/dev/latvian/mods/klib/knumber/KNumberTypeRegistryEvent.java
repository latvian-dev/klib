package dev.latvian.mods.klib.knumber;

import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;
import dev.latvian.mods.klib.registry.CustomRegistryTypeEvent;

public class KNumberTypeRegistryEvent extends CustomRegistryTypeEvent<KNumber> {
	public KNumberTypeRegistryEvent(CustomRegistryTypeCollector<KNumber> registry) {
		super(registry);
	}
}
