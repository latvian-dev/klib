package dev.latvian.mods.klib.block.filter;

import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;
import dev.latvian.mods.klib.registry.CustomRegistryTypeEvent;

public class BlockFilterTypeRegistryEvent extends CustomRegistryTypeEvent<BlockFilter> {
	public BlockFilterTypeRegistryEvent(CustomRegistryTypeCollector<BlockFilter> registry) {
		super(registry);
	}
}
