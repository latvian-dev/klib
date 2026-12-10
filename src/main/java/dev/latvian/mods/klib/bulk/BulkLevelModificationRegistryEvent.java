package dev.latvian.mods.klib.bulk;

import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;
import dev.latvian.mods.klib.registry.CustomRegistryTypeEvent;

public class BulkLevelModificationRegistryEvent extends CustomRegistryTypeEvent<BulkLevelModification> {
	public BulkLevelModificationRegistryEvent(CustomRegistryTypeCollector<BulkLevelModification> registry) {
		super(registry);
	}
}
